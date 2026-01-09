package com.zhou.app.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhou.app.entity.model.AppModel;
import com.zhou.app.service.IAppService;
import com.zhou.app.mapper.AppModelMapper;
import org.springframework.stereotype.Service;

@Service
public class AppServiceImpl extends ServiceImpl<AppModelMapper, AppModel> implements IAppService {
}
