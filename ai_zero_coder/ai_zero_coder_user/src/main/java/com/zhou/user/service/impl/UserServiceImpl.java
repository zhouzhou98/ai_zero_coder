package com.zhou.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhou.user.entity.model.UserModel;
import com.zhou.user.mapper.UserModelMapper;
import com.zhou.user.service.IUserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserModelMapper, UserModel> implements IUserService {
}
