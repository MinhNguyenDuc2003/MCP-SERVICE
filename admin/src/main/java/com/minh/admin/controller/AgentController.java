package com.minh.admin.controller;

import com.minh.admin.data.vo.AgentVo;
import com.minh.admin.model.filter.AgentFilter;
import com.minh.admin.service.AgentService;
import com.minh.constants.EndPoint;
import com.minh.model.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Agent Management")
@RestController
@RequestMapping(EndPoint.Agent.AGENTS)
@RequiredArgsConstructor
public class AgentController {

    private final AgentService agentService;

    @PostMapping("/paging")
    public ApiResponse<Page<AgentVo>> getPaging(@RequestBody AgentFilter filter) {
        return ApiResponse.ok(agentService.getPaging(filter));
    }

    @GetMapping("/active")
    public ApiResponse<List<AgentVo>> getActiveAgents() {
        return ApiResponse.ok(agentService.getActiveAgents());
    }

    @GetMapping("/{id}")
    public ApiResponse<AgentVo> getOne(@PathVariable UUID id) {
        return ApiResponse.ok(agentService.getOne(id));
    }

    @PostMapping
    public ApiResponse<AgentVo> create(@RequestBody AgentVo agentVo) {
        return ApiResponse.ok(agentService.create(agentVo));
    }

    @PutMapping("/{id}")
    public ApiResponse<AgentVo> update(@PathVariable UUID id, @RequestBody AgentVo agentVo) {
        return ApiResponse.ok(agentService.update(id, agentVo));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable UUID id) {
        agentService.delete(id);
        return ApiResponse.ok();
    }
}
