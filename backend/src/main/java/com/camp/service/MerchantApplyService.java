package com.camp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.camp.entity.MerchantApply;

public interface MerchantApplyService extends IService<MerchantApply> {
    /** 用户提交入驻申请 */
    MerchantApply submit(Integer userId, MerchantApply apply);
    /** 管理端审核 */
    boolean audit(Integer id, Integer status, Integer adminId, String rejectReason);
}
