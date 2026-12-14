package com.camp.controller.merchant;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.camp.common.Result;
import com.camp.entity.Camp;
import com.camp.entity.CampItem;
import com.camp.mapper.CampItemMapper;
import com.camp.mapper.CampMapper;
import com.camp.service.CampService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 商户-我的营地管理 */
@RestController
@RequestMapping("/merchant/camp")
public class MerchantCampController {

    @Autowired
    private CampService campService;
    @Autowired
    private CampMapper campMapper;
    @Autowired
    private CampItemMapper campItemMapper;

    /** 校验营地归属，返回 null 表示通过；否则返回错误结果 */
    private String checkOwner(Integer campId, Integer merchantId) {
        Camp camp = campService.findById(campId);
        if (camp == null) return "营地不存在";
        if (camp.getMerchantId() == null || !camp.getMerchantId().equals(merchantId)) return "无权限操作该营地";
        return null;
    }

    /** 某营地的租借物品列表（含下架） */
    @GetMapping("/{campId}/items")
    public Result<List<CampItem>> items(@PathVariable Integer campId,
                                        @RequestAttribute("userId") Integer merchantId) {
        String err = checkOwner(campId, merchantId);
        if (err != null) return Result.error(err);
        return Result.success(campItemMapper.selectList(new LambdaQueryWrapper<CampItem>()
                .eq(CampItem::getCampId, campId)
                .orderByAsc(CampItem::getId)));
    }

    /** 新增租借物品 */
    @PostMapping("/{campId}/items")
    public Result<Void> addItem(@PathVariable Integer campId,
                                @RequestBody CampItem item,
                                @RequestAttribute("userId") Integer merchantId) {
        String err = checkOwner(campId, merchantId);
        if (err != null) return Result.error(err);
        if (item.getName() == null || item.getName().trim().isEmpty()) return Result.error("请填写物品名称");
        if (item.getPrice() == null || item.getPrice().signum() < 0) return Result.error("请填写正确的租金");
        item.setId(null);
        item.setCampId(campId);
        if (item.getStock() == null) item.setStock(10);
        if (item.getStatus() == null) item.setStatus(1);
        return campItemMapper.insert(item) > 0 ? Result.success() : Result.error("新增失败");
    }

    /** 编辑租借物品 */
    @PutMapping("/{campId}/items/{itemId}")
    public Result<Void> updateItem(@PathVariable Integer campId,
                                   @PathVariable Integer itemId,
                                   @RequestBody CampItem item,
                                   @RequestAttribute("userId") Integer merchantId) {
        String err = checkOwner(campId, merchantId);
        if (err != null) return Result.error(err);
        CampItem existing = campItemMapper.selectById(itemId);
        if (existing == null || !campId.equals(existing.getCampId())) return Result.error("物品不存在");
        item.setId(itemId);
        item.setCampId(campId);
        return campItemMapper.updateById(item) > 0 ? Result.success() : Result.error("修改失败");
    }

    /** 删除租借物品 */
    @DeleteMapping("/{campId}/items/{itemId}")
    public Result<Void> deleteItem(@PathVariable Integer campId,
                                   @PathVariable Integer itemId,
                                   @RequestAttribute("userId") Integer merchantId) {
        String err = checkOwner(campId, merchantId);
        if (err != null) return Result.error(err);
        CampItem existing = campItemMapper.selectById(itemId);
        if (existing == null || !campId.equals(existing.getCampId())) return Result.error("物品不存在");
        return campItemMapper.deleteById(itemId) > 0 ? Result.success() : Result.error("删除失败");
    }

    /** 我的营地列表（分页） */
    @GetMapping("/list")
    public Result<Page<Camp>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer status,
            @RequestAttribute("userId") Integer merchantId) {
        LambdaQueryWrapper<Camp> q = new LambdaQueryWrapper<>();
        q.eq(Camp::getMerchantId, merchantId);
        if (status != null) q.eq(Camp::getStatus, status);
        q.orderByDesc(Camp::getCreateTime);
        return Result.success(campMapper.selectPage(new Page<>(page, pageSize), q));
    }

    /** 详情（必须是自己的营地） */
    @GetMapping("/{id}")
    public Result<Camp> detail(@PathVariable Integer id,
                               @RequestAttribute("userId") Integer merchantId) {
        Camp camp = campService.findById(id);
        if (camp == null) return Result.error("营地不存在");
        if (camp.getMerchantId() == null || !camp.getMerchantId().equals(merchantId)) {
            return Result.error("无权限操作该营地");
        }
        return Result.success(camp);
    }

    /** 新增营地 */
    @PostMapping
    public Result<Void> add(@RequestBody Camp camp,
                            @RequestAttribute("userId") Integer merchantId) {
        camp.setMerchantId(merchantId);
        if (camp.getStatus() == null) camp.setStatus(1);
        return campService.add(camp) ? Result.success() : Result.error("新增失败");
    }

    /** 编辑营地 */
    @PutMapping
    public Result<Void> update(@RequestBody Camp camp,
                               @RequestAttribute("userId") Integer merchantId) {
        Camp existing = campService.findById(camp.getId());
        if (existing == null) return Result.error("营地不存在");
        if (existing.getMerchantId() == null || !existing.getMerchantId().equals(merchantId)) {
            return Result.error("无权限操作该营地");
        }
        camp.setMerchantId(merchantId);
        return campService.update(camp) ? Result.success() : Result.error("修改失败");
    }

    /** 上下架 */
    @PutMapping("/{id}/status")
    public Result<Void> toggleStatus(@PathVariable Integer id,
                                     @RequestBody java.util.Map<String, Integer> body,
                                     @RequestAttribute("userId") Integer merchantId) {
        Camp existing = campService.findById(id);
        if (existing == null) return Result.error("营地不存在");
        if (existing.getMerchantId() == null || !existing.getMerchantId().equals(merchantId)) {
            return Result.error("无权限操作该营地");
        }
        Integer status = body.get("status");
        return campService.updateStatus(id, status) ? Result.success() : Result.error("操作失败");
    }

    /** 删除（逻辑删除） */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id,
                               @RequestAttribute("userId") Integer merchantId) {
        Camp existing = campService.findById(id);
        if (existing == null) return Result.error("营地不存在");
        if (existing.getMerchantId() == null || !existing.getMerchantId().equals(merchantId)) {
            return Result.error("无权限操作该营地");
        }
        return campService.delete(id) ? Result.success() : Result.error("删除失败");
    }
}
