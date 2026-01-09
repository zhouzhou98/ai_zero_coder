package com.zhou.app.web.controller;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zhou.app.entity.model.AppModel;
import com.zhou.app.entity.request.AppAddRequest;
import com.zhou.app.entity.request.AppQueryRequest;
import com.zhou.app.entity.request.AppUpdateRequest;
import com.zhou.app.entity.request.DeleteAppRequest;
import com.zhou.app.entity.vo.AppVo;
import com.zhou.app.executor.cmd.AppCmd;
import com.zhou.app.executor.query.AppQuery;
import com.zhou.common.entity.resp.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import static com.zhou.common.interceptor.LoginInterceptor.threadLocal;

@RestController
@RequestMapping("/api/v1/app")
public class AppController {

    @Autowired
    private AppQuery appQuery;

    @Autowired
    private AppCmd appCmd;

    @PostMapping("/add")
    public Result<Long> add(@RequestBody AppAddRequest req) {
        Long appId = appCmd.add(req.getInitPrompt());
        return Result.success(appId);
    }

    @PostMapping("/update")
    public Result<Void> update(@RequestBody AppUpdateRequest req) {
        appCmd.update(req.getId(), req.getAppName());
        return Result.success();
    }

    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody DeleteAppRequest req) {
        appCmd.delete(req.getId());
        return Result.success();
    }

    @GetMapping("/query")
    public Result<AppVo> query(long id) {
        var appVo = appQuery.queryById(id);
        return Result.success(appVo);
    }

    @PostMapping("/queryPage")
    public Result<IPage<AppVo>> queryPage(@RequestBody AppQueryRequest req) {
        // 这里假定 AppQuery 有一个 queryPage 方法，参数为 AppQueryRequest，返回 IPage<AppVo>
        IPage<AppVo> page = appQuery.queryPage(req);
        return Result.success(page);
    }

    @GetMapping(value = "/chat/gen/code", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<Result<String>>> genCode(
            @RequestParam("appId") Long appId,
            @RequestParam("message") String message
    ) {
        Long userId = threadLocal.get().getUserId();
        Flux<Result<String>> contentFlux = appCmd.genCode(appId, message, userId);
        return contentFlux
                .map(chunk -> ServerSentEvent.<Result<String>>builder().data(chunk).build())
                .concatWith(Mono.just(ServerSentEvent.<Result<String>>builder()
                        .event("done")
                        .data(null)
                        .build()));
    }
}
