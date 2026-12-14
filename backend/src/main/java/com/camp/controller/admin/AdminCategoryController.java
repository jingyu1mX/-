package com.camp.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.camp.common.Result;
import com.camp.entity.Category;
import com.camp.mapper.CategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 后台：营地分类管理 */
@RestController
@RequestMapping("/admin/category")
public class AdminCategoryController {

    @Autowired
    private CategoryMapper categoryMapper;

    @GetMapping("/list")
    public Result<List<Category>> list() {
        return Result.success(categoryMapper.selectList(
            new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort)));
    }

    @PostMapping
    public Result add(@RequestBody Category category) {
        return categoryMapper.insert(category) > 0 ? Result.success() : Result.error("添加失败");
    }

    @PutMapping
    public Result update(@RequestBody Category category) {
        return categoryMapper.updateById(category) > 0 ? Result.success() : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        return categoryMapper.deleteById(id) > 0 ? Result.success() : Result.error("删除失败");
    }
}
