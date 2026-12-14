package com.camp.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.camp.common.Result;
import com.camp.entity.Region;
import com.camp.service.RegionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 后台：地区管理 */
@RestController
@RequestMapping("/admin/region")
public class AdminRegionController {

    @Autowired
    private RegionService regionService;

    @GetMapping("/list")
    public Result<List<Region>> list() {
        return Result.success(regionService.list(new LambdaQueryWrapper<Region>().orderByAsc(Region::getSort)));
    }

    @PostMapping
    public Result add(@RequestBody Region region) {
        return regionService.save(region) ? Result.success() : Result.error("添加失败");
    }

    @PutMapping
    public Result update(@RequestBody Region region) {
        return regionService.updateById(region) ? Result.success() : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        return regionService.removeById(id) ? Result.success() : Result.error("删除失败");
    }
}
