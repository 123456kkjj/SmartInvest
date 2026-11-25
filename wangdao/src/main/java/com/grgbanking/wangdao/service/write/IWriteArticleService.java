package com.grgbanking.wangdao.service.write;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.WriteArticle;
import com.grgbanking.wangdao.domain.param.write.common.WriteDeleteRequest;
import com.grgbanking.wangdao.domain.param.write.example.WriteExampleArticleAddRequest;
import com.grgbanking.wangdao.domain.param.write.example.WriteExampleArticleQueryRequest;
import com.grgbanking.wangdao.domain.param.write.example.WriteExampleArticleResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * @author huangliwen
 * @date 2025/6/5 9:42
 * @description:
 */
public interface IWriteArticleService extends IService<WriteArticle> {


    /**
     * 新增范文
     * @param req
     * @return 范文id
     */

    Long addArticle(WriteExampleArticleAddRequest req);

    /**
     * 分页查询范文
     * @param req
     * @return 分页数据
     */
    IPage<WriteExampleArticleResponse> queryPage(WriteExampleArticleQueryRequest req);

    /**
     * 根据id删除范文
     * @param id
     * @return id
     */
    Long deleteArticle(Long id);

    /**
     * 根据id更新范文
     * @param id
     * @param req
     * @return
     */
    Long updateArticle(Long id, WriteExampleArticleAddRequest req);

    WriteExampleArticleResponse getArticleDetail(Long id);

    IPage<WriteExampleArticleResponse> queryMyFavorPage(WriteExampleArticleQueryRequest req);

    /**
     * 收藏范文
     * @param id
     * @return
     */
    Long favorArticle(Long id);

    /**
     * 取消收藏范文
     * @param id
     * @return
     */
    Long unFavorArticle(Long id);

    boolean existByClassificationId(Long subClassificationId);

    /**
     *
     */
    List<WriteExampleArticleResponse> getSuggesstionArticle(String keyword);


    /**
     * 批量导入
     * @param
     * @return
     */
    String uploadSampleZip(MultipartFile file) throws IOException;

    List<WriteArticle> selectByIds(List<Long> ids);

    void batchDelete(WriteDeleteRequest req);
}
