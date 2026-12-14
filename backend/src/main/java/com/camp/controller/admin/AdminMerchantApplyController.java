package com.camp.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.camp.common.Result;
import com.camp.entity.MerchantApply;
import com.camp.service.MerchantApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/** 后台：商户入驻申请审核 */
@RestController
@RequestMapping("/admin/merchant-apply")
public class AdminMerchantApplyController {

    @Autowired
    private MerchantApplyService merchantApplyService;

    /** 分页查询 */
    @GetMapping("/list")
    public Result<Page<MerchantApply>> list(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int pageSize,
                                             @RequestParam(required = false) Integer status,
                                             @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<MerchantApply> q = new LambdaQueryWrapper<>();
        if (status != null) q.eq(MerchantApply::getStatus, status);
        if (keyword != null && !keyword.isEmpty()) {
            q.and(w -> w.like(MerchantApply::getCampName, keyword)
                .or().like(MerchantApply::getContactName, keyword)
                .or().like(MerchantApply::getContactPhone, keyword));
        }
        q.orderByDesc(MerchantApply::getCreateTime);
        return Result.success(merchantApplyService.page(new Page<>(page, pageSize), q));
    }

    /** 审核通过 */
    @PostMapping("/approve/{id}")
    public Result approve(@PathVariable Integer id,
                          @RequestAttribute("userId") Integer adminId) {
        boolean ok = merchantApplyService.audit(id, 1, adminId, null);
        return ok ? Result.success() : Result.error("申请不存在");
    }

    /** 审核拒绝 */
    @PostMapping("/reject/{id}")
    public Result reject(@PathVariable Integer id,
                         @RequestBody Map<String, String> body,
                         @RequestAttribute("userId") Integer adminId) {
        boolean ok = merchantApplyService.audit(id, 2, adminId, body.get("rejectReason"));
        return ok ? Result.success() : Result.error("申请不存在");
    }

    /** 删除 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        return merchantApplyService.removeById(id) ? Result.success() : Result.error("不存在");
    }

    /** 统计各状态数量 */
    @GetMapping("/stats")
    public Result<Map<String, Long>> stats() {
        Map<String, Long> data = new HashMap<>();
        data.put("pending", merchantApplyService.count(new LambdaQueryWrapper<MerchantApply>().eq(MerchantApply::getStatus, 0)));
        data.put("approved", merchantApplyService.count(new LambdaQueryWrapper<MerchantApply>().eq(MerchantApply::getStatus, 1)));
        data.put("rejected", merchantApplyService.count(new LambdaQueryWrapper<MerchantApply>().eq(MerchantApply::getStatus, 2)));
        return Result.success(data);
    }
}
