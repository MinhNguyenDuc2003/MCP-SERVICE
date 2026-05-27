package com.minh.admin.controller;

import com.minh.admin.data.vo.ToolVo;
import com.minh.admin.dto.request.ToolRequestDto;
import com.minh.admin.model.filter.ToolFilter;
import com.minh.admin.service.ToolService;
import com.minh.constants.EndPoint;
import com.minh.model.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Tool Management")
@RestController
@RequestMapping(EndPoint.Tool.TOOLS)
@RequiredArgsConstructor
public class ToolController {

    private final ToolService toolService;

    @PostMapping("/paging")
    public ApiResponse<Page<ToolVo>> getPaging(@RequestBody ToolFilter filter) {
        return ApiResponse.ok(toolService.getPaging(filter));
    }

    @GetMapping("/active")
    public ApiResponse<List<ToolVo>> getActiveTools() {
        return ApiResponse.ok(toolService.getActiveTools());
    }

    @GetMapping("/{id}")
    public ApiResponse<ToolVo> getOne(@PathVariable UUID id) {
        return ApiResponse.ok(toolService.getOne(id));
    }

    @PostMapping
    public ApiResponse<ToolVo> create(@RequestBody ToolVo toolVo) {
        return ApiResponse.ok(toolService.create(toolVo));
    }

    @PutMapping("/{id}")
    public ApiResponse<ToolVo> update(@PathVariable UUID id, @RequestBody ToolVo toolVo) {
        return ApiResponse.ok(toolService.update(id, toolVo));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable UUID id) {
        toolService.delete(id);
        return ApiResponse.ok();
    }

    @PostMapping("/register")
    public ApiResponse<Void> register(@RequestBody ToolRequestDto request) {
        toolService.register(request);
        return ApiResponse.ok();
    }
}
