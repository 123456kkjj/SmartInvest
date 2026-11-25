package com.grgbanking.wangdao.controller.sys;

import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.domain.model.MenuDO;
import com.grgbanking.wangdao.service.system.IMenuService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Comparator;
import java.util.List;

@Api(tags = "管理 - 菜单")
@RestController
@RequestMapping("/system/menu")
@Validated
public class MenuController {

    @Resource
    private IMenuService menuService;

    @PostMapping("/create")
    @ApiOperation(value = "创建菜单")
    public R<Long> createMenu(@Valid @RequestBody MenuDO createReqVO) {
        Long menuId = menuService.createMenu(createReqVO);
        return R.ok(menuId);
    }

    @PutMapping("/update")
    @ApiOperation(value = "修改菜单")
    public R<Boolean> updateMenu(@Valid @RequestBody MenuDO updateReqVO) {
        menuService.updateMenu(updateReqVO);
        return R.ok(true);
    }

    @DeleteMapping("/delete")
    @ApiOperation(value = "删除菜单")
    public R<Boolean> deleteMenu(@RequestParam("id") Long id) {
        menuService.deleteMenu(id);
        return R.ok(true);
    }

    @GetMapping("/list")
    @ApiOperation(value = "获取菜单列表", notes = "用于【菜单管理】界面")
    public R<List<MenuDO>> getMenuList(MenuDO reqVO) {
        List<MenuDO> list = menuService.getMenuList(reqVO);
        list.sort(Comparator.comparing(MenuDO::getSort));
        return R.ok(list);
    }

    @GetMapping("/get")
    @ApiOperation(value = "获取菜单信息")
    public R<MenuDO> getMenu(Long id) {
        MenuDO menu = menuService.getMenu(id);
        return R.ok(menu);
    }

}
