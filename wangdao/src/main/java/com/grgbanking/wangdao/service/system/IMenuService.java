package com.grgbanking.wangdao.service.system;


import com.grgbanking.wangdao.domain.model.MenuDO;

import java.util.Collection;
import java.util.List;

/**
 * 菜单 Service 接口
 *
 */
public interface IMenuService {

    /**
     * 创建菜单
     *
     * @param createReqVO 菜单信息
     * @return 创建出来的菜单编号
     */
    Long createMenu(MenuDO createReqVO);

    /**
     * 更新菜单
     *
     * @param updateReqVO 菜单信息
     */
    void updateMenu(MenuDO updateReqVO);

    /**
     * 删除菜单
     *
     * @param id 菜单编号
     */
    void deleteMenu(Long id);

    /**
     * 筛选菜单列表
     *
     * @param reqVO 筛选条件请求 VO
     * @return 菜单列表
     */
    List<MenuDO> getMenuList(MenuDO reqVO);

    /**
     * 获得菜单
     *
     * @param id 菜单编号
     * @return 菜单
     */
    MenuDO getMenu(Long id);

    /**
     * 获得菜单
     *
     * @param ids 菜单id列表
     * @return 菜单
     */
    List<MenuDO> getMenuByIds(Collection<Long> ids);

    /**
     * 过滤掉关闭的菜单及其子菜单
     *
     * @param menuList 菜单列表
     * @return 过滤后的菜单列表
     */
    List<MenuDO> filterDisableMenus(List<MenuDO> menuList);

    /**
     * 生成菜单树
     * @param menuList 菜单列表
     * @return 菜单树
     */
    List<MenuDO> buildMenuTree(List<MenuDO> menuList);
}
