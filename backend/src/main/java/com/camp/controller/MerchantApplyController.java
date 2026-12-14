package com.camp.controller;

import com.camp.common.Result;
import com.camp.entity.MerchantApply;
import com.camp.service.MerchantApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/** 用户端：商户入驻申请 */
@RestController
@RequestMapping("/user/merchant-apply")
public class MerchantApplyController {

    @Autowired
    private MerchantApplyService merchantApplyService;

    /** 提交入驻申请 */
    @PostMapping("/submit")
    public Result<MerchantApply> submit(@RequestBody MerchantApply apply,
                                         @RequestAttribute("userId") Integer userId) {
        if (apply.getCampName() == null || apply.getContactPhone() == null) {
            return Result.error("营地名称和联系电话不能为空");
        }
        if (apply.getProvince() == null || apply.getProvince().isEmpty()) {
            return Result.error("请选择所在省份");
        }
        // 由前端级联选择的 province 作为 region_name 冗余字段
        if (apply.getRegionName() == null || apply.getRegionName().isEmpty()) {
            apply.setRegionName(apply.getProvince());
        }
        return Result.success(merchantApplyService.submit(userId, apply));
    }

    /** 我的申请记录 */
    @GetMapping("/my")
    public Result list(@RequestAttribute("userId") Integer userId) {
        return Result.success(merchantApplyService.lambdaQuery()
            .eq(MerchantApply::getUserId, userId)
            .orderByDesc(MerchantApply::getCreateTime)
            .list());
    }
}
