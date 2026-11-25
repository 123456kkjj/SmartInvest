package com.grgbanking.wangdao.service.write.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import com.grgbanking.wangdao.base.constant.FileParserTaskTypeEnum;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.domain.model.WriteMaterial;
import com.grgbanking.wangdao.domain.param.enums.DataFileStatusEnum;
import com.grgbanking.wangdao.domain.param.file.FileDataDTO;
import com.grgbanking.wangdao.domain.param.file.FileUploadResult;
import com.grgbanking.wangdao.domain.param.write.common.WriteDeleteRequest;
import com.grgbanking.wangdao.domain.param.write.material.WriteMaterialLabelReq;
import com.grgbanking.wangdao.domain.param.write.material.*;
import com.grgbanking.wangdao.domain.param.write.parser.FileParserResultDTO;
import com.grgbanking.wangdao.mapper.WriteMaterialMapper;
import com.grgbanking.wangdao.service.system.ISysFileInfoService;
import com.grgbanking.wangdao.service.system.ISysFileParserService;
import com.grgbanking.wangdao.service.write.IWriteMaterialService;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 *  Service实现
 *
 * @author lin
 * @date 2025-06-12
 */
@Slf4j
@Service
public class WriteMaterialServiceImpl extends ServiceImpl<WriteMaterialMapper, WriteMaterial> implements IWriteMaterialService {

    private static final String BIAS = "/";
    private static final String COMMA = ",";
    //根节点
    private static final  long ROOT = -1;

    private static  final Integer MATERIAL_TYPE_FOLDER = 1;

    private static  final Integer MATERIAL_TYPE_FILE = 2;

    @Resource
    private ISysFileInfoService fileInfoService;
    @Resource
    private ISysFileParserService fileParserService;

    @Override
    public void createFolder(Long parentId, String folderName) {
        Assert.notBlank(folderName, "文件夹名称不能为空");
        Assert.isFalse(folderName.contains(BIAS), "文件夹名称不能包含斜线(/)");

        if (Objects.isNull(parentId)) {
            parentId = ROOT;
        }

        WriteMaterial parent = null;
        if(!ObjectUtil.equal(ROOT,parentId)) {
            parent = this.getById(parentId);
            Assert.notNull(parent, "参数parentId对应的父文件夹不存在");
        }

        Long userId = AuthenticationContextHolder.getUserId();
        long count = baseMapper.countByNameAndParentId(parentId, folderName, MATERIAL_TYPE_FOLDER, userId);
        Assert.isFalse( count > 0, "当前文件夹已存在，不能重复新增");
        WriteMaterial folder = new WriteMaterial();
        folder.setParentId(parentId);
        folder.setFileName(folderName);

        //设置path
        if(parent!=null){
            folder.setPath(parent.getPath()+BIAS+folderName);
        }else{
            folder.setPath(BIAS+folderName);
        }
        this.saveOrUpdate(folder);
        //保存成功，就可以得到新建文件夹的id，然后设置并更新parentFolderIds
        if(parent != null){
            folder.setParentFolderIds(parent.getParentFolderIds() + COMMA + folder.getId());
        }else{
            folder.setParentFolderIds(folder.getId().toString());
        }
        this.update(Wrappers.<WriteMaterial>lambdaUpdate()
                .eq(WriteMaterial::getId,folder.getId())
                .set(WriteMaterial::getParentFolderIds, folder.getParentFolderIds()));
    }

    @Override
    public List<WriteMaterialResponse> getList(WriteMaterialReq materialReq) {

        Long userId = AuthenticationContextHolder.getUserId();
        List<WriteMaterial> list = baseMapper.selectList(userId, materialReq);

        if (CollectionUtils.isEmpty(list)) {
            return Lists.newArrayList();
        }

        //计算每个文件夹大小
        // handleSizeForFolders(list, userId);

        //转换显示类
        List<WriteMaterialResponse> result = BeanUtil.copyToList(list,WriteMaterialResponse.class);

        //查询文件夹下文件总数和成功解析的文件数
        this.handleParserProcess(result);

        return result;
    }

    @Override
    public void uploadFileAndFolder(DataFileUploadReqVO uploadReqVO) {
        final Long folderId = uploadReqVO.getFolderId();
        String parentPath = "";
        if(folderId!=null && ObjectUtil.notEqual(folderId, ROOT)) {
            WriteMaterial parent = this.getById(folderId);
            Assert.isFalse(parent == null, "folderId参数无对应文件夹数据");
            parentPath = parent.getPath();
        }

        MultipartFile[] files = uploadReqVO.getFiles();
        Assert.notEmpty(files, "空文件夹无法上传");

        Long loginUserId = AuthenticationContextHolder.getUserId();

        // 判断文件夹是否存在
        long count = baseMapper.countByNameAndParentId(uploadReqVO.getFolderId(), uploadReqVO.getFolderName(), MATERIAL_TYPE_FOLDER, loginUserId);
        Assert.isFalse(count > 0, "当前文件夹已存在，不能重复新增");

        Map<String,Long> folderPathAndId = new HashMap<>();
        // 新增文件夹
        for (MultipartFile file :files){
            //获取源文件名，如果前端以上传文件夹的方式，源文件名会是相对路径形式。
            String oriFileName = file.getOriginalFilename();
            if(StrUtil.isNotEmpty(oriFileName) && oriFileName.contains(BIAS)){//说明传了含文件夹路径
                //处理文件夹，并返回最后一级文件夹id
                Long folderParentId = doHandleForUploadFolder(folderId, oriFileName, folderPathAndId, parentPath);
                String fileName = oriFileName.substring(oriFileName.lastIndexOf(BIAS)+1);//取到文件名，避免带路径
                //根据文件名和所属文件夹id，检查是否存在，不存在则上传，存在则不处理，这个可能待确认
                doCreateFile(folderParentId, fileName, null, file);
            }else{
                //是直接上传文件，则处理上传即可
                doCreateFile(folderId, oriFileName, null, file);
            }
        }
    }

    /**
     * 处理文件夹，并返回最后一级文件夹id
     * @param folderId
     * @param oriFileName
     * @param folderPathAndId
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public Long doHandleForUploadFolder(final Long folderId,String oriFileName,Map<String,Long> folderPathAndId,
                                        String parentPath){
        String path = oriFileName.substring(0,oriFileName.lastIndexOf(BIAS));//含文件夹的路径

        String[] split = path.split(BIAS);

        String folderPath = parentPath;
        Long folderParentId = folderId;
        //先循环处理文件夹的问题，并记录最后一级文件夹id
        for (int i = 0; i < split.length; i++) {
            String folderName = split[i];
            folderPath += (BIAS+folderName);
            //校验下是否存在,不存在则新增
            Long fId = folderPathAndId.get(folderPath);
            if(fId == null){
                //没有从从map中获取到的话，则先查数据库存不存在这个文件夹，不存在则新增这个文件夹
               // WriteMaterial dataFolder = dataFolderMapper.getByNameAndParentId(folderParentId, folderName);
                WriteMaterial exit=new WriteMaterial();
                exit.setParentId(folderParentId);
                exit.setFileName(folderName);
                exit.setMaterialType(MATERIAL_TYPE_FOLDER);
                exit.setCreateId(AuthenticationContextHolder.getUserId());
                List<WriteMaterial> resourceCatalogList = baseMapper.findResourceCatalogList(exit);
                if(CollectionUtil.isEmpty(resourceCatalogList)){
                    //不存在则新增
                    WriteMaterial folder = new WriteMaterial();
//                    folder.setParentId(folderParentId).setName(folderName).setUsername(username)
//                            .setCreator(userId).setUpdater(userId);
                    folder.setParentId(folderParentId);
                    folder.setFileName(folderName);
                    //设置path
                    folder.setPath(folderPath);
                    this.save(folder);
                    //新增后记录新增文件夹的id，后续从map缓存中取即可
                    fId = folder.getId();
                    //保存后，更新下parentFolderIds字段
                    String parentFolderIds;
                    WriteMaterial parent = this.getById(folderParentId);
                    if(parent!=null){
                        parentFolderIds = parent.getParentFolderIds()+COMMA+fId;
                    }else{
                        parentFolderIds = ""+fId;
                    }
                    this.update(Wrappers.<WriteMaterial>lambdaUpdate()
                            .eq(WriteMaterial::getId,folder.getId())
                            .set(WriteMaterial::getParentFolderIds, parentFolderIds));
                }else{
                    //存在则获取存在的id
                    WriteMaterial dataFolder=resourceCatalogList.get(0);
                    fId = dataFolder.getId();
                }
                //记录文件夹的id，后续从map缓存中取即可
                folderPathAndId.put(folderPath,fId);
            }
            //设置下一次遍历时的文件夹父id
            folderParentId = fId;
        }
        //循环之后的folderParentId即最后一级的文件夹id，即文件所属的文件夹id
        return folderParentId;
    }

    @Override
    @SneakyThrows
    @Transactional(rollbackFor = Exception.class)
    public void uploadFile(DataFileUploadReqVO uploadReqVO) {
        Long folderId = uploadReqVO.getFolderId();
        Long userId = AuthenticationContextHolder.getUserId();
        //先检查下文件夹id对应的文件夹，是否属于当前用户
        if(folderId != null) {
            Assert.isFalse(countByNameAndId(uploadReqVO.getFolderId(),null,MATERIAL_TYPE_FOLDER,userId)==0, "无此文件夹，无法在此文件夹下上传文件");
        }
        MultipartFile[] files = uploadReqVO.getFiles();
        Assert.isFalse(files==null || files.length==0,"无上传文件信息");
        String path = uploadReqVO.getPath();
        //return success(fileService.createFile(file.getOriginalFilename(), path, IoUtil.readBytes(file.getInputStream())));
        List<WriteMaterial> parent = selectFile(uploadReqVO.getFolderId(),MATERIAL_TYPE_FILE,userId);
        for (MultipartFile file : files) {
            String oriFileName = file.getOriginalFilename();
            for (WriteMaterial dataFile : parent) {
                if (dataFile.getFileName().equals(oriFileName)){
                    deleteFile(dataFile.getId());
                }
            }
            if(StrUtil.isNotEmpty(oriFileName) && oriFileName.contains("/")){//说明传了含文件夹路径
                oriFileName = oriFileName.substring(oriFileName.lastIndexOf("/")+1);//取到文件名，避免带路径
            }
            doCreateFile(folderId, oriFileName, path, file);
        }
    }

    /**
     * 执行上传文件，并保存对应信息
     * @param folderId
     * @param oriFileName
     * @param path
     * @param file
     */
    @SneakyThrows
    private void doCreateFile(Long folderId, String oriFileName, String path, MultipartFile file) {
        byte[] content = IoUtil.readBytes(file.getInputStream());
        FileUploadResult fileUploadResult = fileInfoService.uploadFile(file);

        // 如果 name 为空，则使用 path 填充
        if (StrUtil.isEmpty(oriFileName)) {
            oriFileName = path;
        }

        String filePath = BIAS + oriFileName;
        if (Objects.nonNull(folderId)) {
            WriteMaterial folder = this.getById(folderId);
            if (Objects.nonNull(folder) && StrUtil.isNotBlank(folder.getPath())) {
                filePath = folder.getPath() + filePath;
            }
        }

        //保存DataFileDO
        WriteMaterial dataFileDO = new WriteMaterial();
        dataFileDO.setFileName(oriFileName);
        dataFileDO.setMaterialType(MATERIAL_TYPE_FILE);
        dataFileDO.setFileId(fileUploadResult.getId());
        dataFileDO.setParentId(folderId);
        dataFileDO.setUrl(fileUploadResult.getFileUrl());
        dataFileDO.setMaterialSize((long) content.length);
        dataFileDO.setMaterialStatus(DataFileStatusEnum.PARSING.getStatus());//默认解析中状态
        dataFileDO.setPath(filePath);

        this.saveOrUpdate(dataFileDO);

        //执行文件解析，注意根据解析结果，更新dataFileDO.setStatus状态，状态定义在DataFileStatusEnum中
        parseFile(dataFileDO);
    }

    /**
     * 递归处理文件夹及其子文件
     * @param folderId 文件夹ID
     */
    @Transactional
    public void retryFilesInFolder(Long folderId) {
        // 获取文件夹下的所有直接子项
        List<WriteMaterial> children = baseMapper.selectByParentId(folderId);
        if (CollectionUtil.isEmpty(children)) {
            return;
        }

        for (WriteMaterial child : children) {
            if (child.getMaterialType().equals(MATERIAL_TYPE_FOLDER)) {
                // 如果是子文件夹，递归处理
                retryFilesInFolder(child.getId());
            } else if (child.getMaterialType().equals(MATERIAL_TYPE_FILE)
                    && DataFileStatusEnum.FAILED.equalsValue(child.getMaterialStatus())) {
                parseFile(child);
            }
        }
    }

    /**
     * 综合方法：处理单个实体或整个文件夹树
     * @param entityId 要处理的实体ID
     */
    @Transactional
    public void retryAll(Long entityId) {
        WriteMaterial material = baseMapper.selectById(entityId);
        if (material.getMaterialType().equals(MATERIAL_TYPE_FOLDER)) {
            // 如果是文件夹，处理整个文件夹树
            retryFilesInFolder(entityId);
        } else if (material.getMaterialType().equals(MATERIAL_TYPE_FILE)
                && DataFileStatusEnum.FAILED.equalsValue(material.getMaterialStatus())) {
            parseFile(material);
        }
    }

    /**
     * 文件解析
     */
    public void parseFile(WriteMaterial dataFileDO){

        Long fileId= dataFileDO.getFileId();
        if (Objects.isNull(fileId)) {
            return;
        }
        Long id = dataFileDO.getId();

        // 在执行异步操作前保存安全上下文
        final SecurityContext context = SecurityContextHolder.getContext();
        // 异步执行
        ThreadUtil.execAsync(() -> {
            // 在新线程中设置安全上下文
            SecurityContextHolder.setContext(context);

            // 异步执行，文件可能还没入库，无法查询到记录，故轮询
            FileDataDTO fileData = null;
            for (int i = 0; i < 5; i++) {
                try {
                    fileData = fileInfoService.getDataById(fileId);
                    break;
                } catch (Exception e) {
                    ThreadUtil.sleep(3000);
                }
            }

            Integer materialStatus = DataFileStatusEnum.PARSING.getStatus();
            String remark = null;
            try {

                Assert.notNull(fileData, "文件获取失败");
                // 执行文件解析（异步回调）
                fileParserService.asyncStart(id.toString(), FileParserTaskTypeEnum.MATERIAL, fileId);
            } catch (Exception e) {
                materialStatus=DataFileStatusEnum.FAILED.getStatus();
                remark = e.getMessage();
                log.error("id:{}file parser error:{}", id, e.getMessage(),e);
            }

            this.update(Wrappers.<WriteMaterial>lambdaUpdate()
                    .eq(WriteMaterial::getId, id)
                    .set(WriteMaterial::getMaterialStatus, materialStatus)
                    .set(WriteMaterial::getRemark, remark));
        });
    }

    /**
     * 解析中文件超时扫描
     */
    @Scheduled(fixedRate = 600000) // 每10分钟执行一次清理
    public void parserStatusListener() {
        long timeout = 30; // 30分钟超时
        LocalDateTime now = LocalDateTime.now();

        List<WriteMaterial> list = this.list(Wrappers.<WriteMaterial>lambdaQuery()
                .eq(WriteMaterial::getMaterialStatus, DataFileStatusEnum.PARSING.getStatus())
        );

        for (WriteMaterial entity : list) {
            LocalDateTime createTime = entity.getCreateTime();

            try {
                FileParserResultDTO parserResult = fileParserService.getResultByFileId(entity.getFileId());
                if (Objects.nonNull(parserResult) && StringUtils.isNotBlank(parserResult.getMd_content())) {
                    baseMapper.updateByCompeted(entity.getId(), parserResult.getMd_content());
                    continue;
                }

                Duration duration = Duration.between(createTime, now);
                long minutes = duration.toMinutes();
                if (minutes >= timeout) {
                    baseMapper.updateByFailed(entity.getId(), "文件解析等待超时");
                    continue;
                }
            } catch (Exception e) {
                log.error("[素材库] 解析中文件超时处理 - 失败：{}", entity.getId(), e);
            }
        }
    }

    /**
     * 文件删除
     * @param id
     */
    private void deleteFile(Long id) {
        WriteMaterial material = this.getById(id);
        if (ObjectUtil.isNotEmpty(material)&&ObjectUtil.isNotEmpty(material.getFileId())) {
            fileInfoService.deleteFileById(material.getFileId());
            this.removeById(id);
        }


    }

    @Override
    public void del(WriteDeleteRequest ids) {
        delete(ids.getIds(),AuthenticationContextHolder.getUserId());
    }

    @Override
    public FileExistRspVO existFile(FileNameRspVO fileNameRspVO) {
        List<WriteMaterial> dataFileDOList = getByNameAndParentId(fileNameRspVO.getParentId(),fileNameRspVO.getFileName(),AuthenticationContextHolder.getUserId());

        // 不存在同名文件
        if (dataFileDOList == null || dataFileDOList.size() == 0) {
            FileExistRspVO rspVO = new FileExistRspVO();
            rspVO.setExist(false);
            return rspVO;
        }

        FileExistRspVO rspVO = new FileExistRspVO();
        List<String> existNames = new ArrayList<>();
        for (WriteMaterial dataFileDO : dataFileDOList) {
            existNames.add(dataFileDO.getFileName());
        }
        rspVO.setExist(true);
        rspVO.setExistName(existNames);
        return rspVO;
    }

    @Override
    public DataFolderExistRspVO existFolder(Long folderId, String folderName) {
        //// 判断文件夹是否存在
        WriteMaterial writeMaterial=new WriteMaterial();
        writeMaterial.setParentId(folderId);
        writeMaterial.setFileName(folderName);
        writeMaterial.setMaterialType(MATERIAL_TYPE_FOLDER);
        writeMaterial.setCreateId(AuthenticationContextHolder.getUserId());
        List<WriteMaterial> resourceCatalogList = baseMapper.findResourceCatalogList(writeMaterial);
        DataFolderExistRspVO rspVO = new DataFolderExistRspVO();
        if (CollectionUtil.isEmpty(resourceCatalogList)) {
            rspVO.setExist(false);
        }else {
            rspVO.setExist(true);
        }

        return rspVO;
    }

    @Override
    public void updateWriteLabel(WriteMaterialLabelReq req) {
        WriteMaterial writeMaterial = baseMapper.selectById(req.getMaterialId());
        Assert.isFalse(writeMaterial == null, "id非法");
        String content=String.join(",",req.getLabelNames());
        if (StringUtils.isNotBlank(content)) {
            writeMaterial.setLabelName(content);
            baseMapper.updateById(writeMaterial);
        }


    }

    @Override
    public List<WriteMaterial> getListByIds(List<Long> ids) {
        LambdaQueryWrapper<WriteMaterial> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(WriteMaterial::getId,ids);
        return baseMapper.selectList(queryWrapper);
    }

    private List<WriteMaterial> getByNameAndParentId(Long parentId, List<String> fileName,Long userId) {
        LambdaQueryWrapper<WriteMaterial> queryWrapper = new LambdaQueryWrapper<>();
        if (ObjectUtil.isNotEmpty(parentId)) {
            queryWrapper.eq(WriteMaterial::getParentId,parentId);
        }
        if (CollectionUtil.isNotEmpty(fileName)) {
            queryWrapper.in(WriteMaterial::getFileName,fileName);
        }
        if (ObjectUtil.isNotEmpty(userId)) {
            queryWrapper.eq(BaseEntity::getCreateId,userId);
        }
        queryWrapper.eq(WriteMaterial::getMaterialType,MATERIAL_TYPE_FILE);
        return baseMapper.selectList(queryWrapper);
    }


    /**
     * 递归删除
     * @param menuIds
     */
    private void delete(List<Long> menuIds,Long userId) {

        baseMapper.deleteBatchIds(menuIds);
     //   writeMaterialLebelRelService.delByWriteId(menuIds);
        LambdaQueryWrapper<WriteMaterial> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(WriteMaterial::getParentId, menuIds);
        queryWrapper.eq(BaseEntity::getCreateId,userId);
        List<WriteMaterial> sysMenus = baseMapper.selectList(queryWrapper);
        if (com.baomidou.mybatisplus.core.toolkit.CollectionUtils.isNotEmpty(sysMenus)) {
            List<Long> menuIdList = new ArrayList<>();
            sysMenus.forEach(m -> menuIdList.add(m.getId()));
            this.delete(menuIdList,userId);
        }
    }

    private int countByNameAndId(Long id,String name,Integer materialType,Long userId){
        LambdaQueryWrapper<WriteMaterial> queryWrapper = new LambdaQueryWrapper<>();
        if (ObjectUtil.isNotEmpty(id)) {
            queryWrapper.eq(WriteMaterial::getId,id);
        }
        if (StringUtils.isNotBlank(name)) {
            queryWrapper.eq(WriteMaterial::getFileName,name);
        }
        if (ObjectUtil.isNotEmpty(materialType)) {
            queryWrapper.eq(WriteMaterial::getMaterialType,materialType);
        }
        if (ObjectUtil.isNotEmpty(userId)) {
            queryWrapper.eq(BaseEntity::getCreateId,userId);
        }
        List<WriteMaterial> writeMaterials = this.baseMapper.selectList(queryWrapper);
        return CollectionUtil.isNotEmpty(writeMaterials)?writeMaterials.size():0;
    }

    /**
     * 计算每个文件夹的大小(含子文件夹里的文件大小)
     * @param folders
     */
    private long handleSizeForFolders(List<WriteMaterial> folders,Long userId){
        if(CollectionUtils.isEmpty(folders)){
            return 0L;
        }
        long totalSize = 0;//总大小
        for (WriteMaterial folderDO : folders){
            //
            if(folderDO==null|| ObjectUtil.equal(folderDO.getMaterialType(),MATERIAL_TYPE_FILE)){
                continue;
            }
            //查询直接子文件
            List<WriteMaterial> files = selectFile(folderDO.getId(),MATERIAL_TYPE_FILE,userId);
            long fileSize;
            //计算大小
            if(CollectionUtils.isEmpty(files)){
                fileSize = 0L;
            }else{
                fileSize = files.stream().filter(f->f.getMaterialSize()!=null).mapToLong(f->f.getMaterialSize()).sum();
            }
            files=null;
            //递归调用，查询直接子文件夹,计算大小
            long folderSize = handleSizeForFolders(selectFile(folderDO.getId(), MATERIAL_TYPE_FOLDER,userId),userId);
            //子文件夹大小计算返回后，设置文件夹的大小
            folderDO.setMaterialSize(fileSize+folderSize);
            //加总
            totalSize+=(fileSize+folderSize);
        }
        return totalSize;
    }

    private  List<WriteMaterial> selectFile(Long parentId,Integer materialType,Long userId){
        LambdaQueryWrapper<WriteMaterial> queryWrapper = new LambdaQueryWrapper<>();
        if (ObjectUtil.isNotEmpty(parentId)) {
            queryWrapper.eq(WriteMaterial::getParentId,parentId);
        }
        if (ObjectUtil.isNotEmpty(materialType)) {
            queryWrapper.eq(WriteMaterial::getMaterialType,materialType);
        }
        if (ObjectUtil.isNotEmpty(userId)) {
            queryWrapper.eq(BaseEntity::getCreateId,userId);
        }

        return this.baseMapper.selectList(queryWrapper);
    }

    /**
     * 查询文件夹下文件总数和成功解析的文件数
     */
    private void handleParserProcess(List<WriteMaterialResponse> resultList) {
        Set<Long> idSet = resultList.stream()
                .filter(item -> MATERIAL_TYPE_FOLDER.equals(item.getMaterialType()))
                .map(WriteMaterialResponse::getId)
                .collect(Collectors.toSet());

        Map<Long, WriteMaterialStatsDTO> progressMap = Maps.newHashMap();
        try {
            Map<Long, WriteMaterialStatsDTO> collect = baseMapper.statsStatusAndSize(idSet).stream()
                    .collect(Collectors.toMap(WriteMaterialStatsDTO::getId, Function.identity()));
            progressMap.putAll(collect);
        } catch (Exception e) {
            log.error("[素材库] 列表查询解析进度失败: {}", idSet, e);
        }

        resultList.stream()
                .filter(item -> MATERIAL_TYPE_FOLDER.equals(item.getMaterialType()))
                .forEach(value -> {
                    WriteMaterialStatsDTO progressData = progressMap.get(value.getId());
                    if (Objects.isNull(progressData)) {
                        progressData = new WriteMaterialStatsDTO(value.getId(), 0, 0, 0L);
                    }

                    value.setTotalFileCount(progressData.getTotalCount());
                    value.setSuccessFileCount(progressData.getSuccessCount());
                    value.setMaterialSize(progressData.getTotalSize());
                });
    }
}
