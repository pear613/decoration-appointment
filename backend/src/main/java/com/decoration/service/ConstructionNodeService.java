package com.decoration.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.decoration.dto.ConstructionNodeDTO;
import com.decoration.entity.ConstructionNode;
import java.util.List;

public interface ConstructionNodeService extends IService<ConstructionNode> {
    ConstructionNodeDTO addNode(ConstructionNodeDTO nodeDTO);
    ConstructionNodeDTO updateNode(Long id, ConstructionNodeDTO nodeDTO);
    ConstructionNodeDTO completeNode(Long id, ConstructionNodeDTO nodeDTO);
    ConstructionNodeDTO verifyNode(Long id);
    ConstructionNodeDTO rejectNode(Long id, String rejectReason);
    List<ConstructionNodeDTO> getNodesByOrderId(Long orderId);
    void initDefaultNodes(Long orderId);
}
