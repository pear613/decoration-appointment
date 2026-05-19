package com.decoration.controller;

import com.decoration.common.Result;
import com.decoration.dto.ConstructionNodeDTO;
import com.decoration.service.ConstructionNodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/node")
public class ConstructionNodeController {

    @Autowired
    private ConstructionNodeService nodeService;

    @PostMapping
    public Result<ConstructionNodeDTO> addNode(@RequestBody ConstructionNodeDTO nodeDTO) {
        ConstructionNodeDTO result = nodeService.addNode(nodeDTO);
        return Result.success(result);
    }

    @PutMapping("/{id}")
    public Result<ConstructionNodeDTO> updateNode(@PathVariable Long id, @RequestBody ConstructionNodeDTO nodeDTO) {
        ConstructionNodeDTO result = nodeService.updateNode(id, nodeDTO);
        return Result.success(result);
    }

    @PutMapping("/{id}/complete")
    public Result<ConstructionNodeDTO> completeNode(@PathVariable Long id, @RequestBody(required = false) ConstructionNodeDTO nodeDTO) {
        ConstructionNodeDTO result = nodeService.completeNode(id, nodeDTO);
        return Result.success(result);
    }

    @PutMapping("/{id}/verify")
    public Result<ConstructionNodeDTO> verifyNode(@PathVariable Long id) {
        ConstructionNodeDTO result = nodeService.verifyNode(id);
        return Result.success(result);
    }

    @GetMapping("/list/{orderId}")
    public Result<List<ConstructionNodeDTO>> getNodesByOrderId(@PathVariable Long orderId) {
        List<ConstructionNodeDTO> list = nodeService.getNodesByOrderId(orderId);
        return Result.success(list);
    }
}
