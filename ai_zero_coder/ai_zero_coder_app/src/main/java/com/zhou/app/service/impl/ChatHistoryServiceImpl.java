package com.zhou.app.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhou.app.entity.model.ChatHistoryModel;
import com.zhou.app.mapper.ChatHistoryModelMapper;
import com.zhou.app.service.IChatHistoryService;
import org.springframework.stereotype.Service;

@Service
public class ChatHistoryServiceImpl extends ServiceImpl<ChatHistoryModelMapper, ChatHistoryModel> implements IChatHistoryService {
}
