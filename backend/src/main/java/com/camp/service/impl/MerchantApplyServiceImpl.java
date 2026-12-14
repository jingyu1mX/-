package com.camp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.camp.common.Constants;
import com.camp.entity.MerchantApply;
import com.camp.entity.User;
import com.camp.mapper.MerchantApplyMapper;
import com.camp.mapper.UserMapper;
import com.camp.service.MerchantApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MerchantApplyServiceImpl extends ServiceImpl<MerchantApplyMapper, MerchantApply> implements MerchantApplyService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public MerchantApply submit(Integer userId, MerchantApply apply) {
        apply.setUserId(userId);
        apply.setStatus(0);
        apply.setAuditTime(null);
        apply.setRejectReason(null);
        save(apply);
        return apply;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean audit(Integer id, Integer status, Integer adminId, String rejectReason) {
        MerchantApply m = getById(id);
        if (m == null) return false;
        m.setStatus(status);
        m.setAuditUserId(adminId);
        m.setAuditTime(new java.util.Date());
        if (status == 2) m.setRejectReason(rejectReason);
        updateById(m);

        // 审核通过：把对应用户升级为 merchant 角色（不可逆）
        if (status == 1) {
            User user = userMapper.selectById(m.getUserId());
            if (user != null) {
                user.setRole(Constants.ROLE_MERCHANT);
                userMapper.updateById(user);
            }
        }
        return true;
    }
}
