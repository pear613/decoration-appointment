package com.decoration.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.decoration.dto.ConstructionNodeDTO;
import com.decoration.entity.AppointmentOrder;
import com.decoration.entity.ConstructionNode;
import com.decoration.mapper.AppointmentOrderMapper;
import com.decoration.mapper.ConstructionNodeMapper;
import com.decoration.service.ConstructionNodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ConstructionNodeServiceImpl extends ServiceImpl<ConstructionNodeMapper, ConstructionNode> implements ConstructionNodeService {

    @Autowired
    private AppointmentOrderMapper orderMapper;

    @Override
    public ConstructionNodeDTO addNode(ConstructionNodeDTO nodeDTO) {
        AppointmentOrder order = orderMapper.selectById(nodeDTO.getOrderId());
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }

        ConstructionNode node = new ConstructionNode();
        BeanUtil.copyProperties(nodeDTO, node);
        
        if (StrUtil.isNotBlank(nodeDTO.getImagesJson())) {
            node.setImages(nodeDTO.getImagesJson());
        }
        
        node.setStatus(0);
        this.save(node);

        return getNodeDetail(node.getId());
    }

    @Override
    public ConstructionNodeDTO updateNode(Long id, ConstructionNodeDTO nodeDTO) {
        ConstructionNode node = this.getById(id);
        if (node == null) {
            throw new IllegalArgumentException("节点不存在");
        }

        if (nodeDTO.getStatus() != null && nodeDTO.getStatus() == 1) {
            if (StrUtil.isNotBlank(nodeDTO.getImagesJson())) {
                node.setImages(nodeDTO.getImagesJson());
            }
            if (StrUtil.isNotBlank(nodeDTO.getRemark())) {
                node.setRemark(nodeDTO.getRemark());
            }
            node.setStatus(1);
            node.setRejectReason(null);
        } else {
            BeanUtil.copyProperties(nodeDTO, node);
            if (StrUtil.isNotBlank(nodeDTO.getImagesJson())) {
                node.setImages(nodeDTO.getImagesJson());
            }
        }
        
        this.updateById(node);

        return getNodeDetail(id);
    }

    @Override
    public ConstructionNodeDTO completeNode(Long id, ConstructionNodeDTO nodeDTO) {
        ConstructionNode node = this.getById(id);
        if (node == null) {
            throw new IllegalArgumentException("节点不存在");
        }

        if (nodeDTO != null) {
            if (StrUtil.isNotBlank(nodeDTO.getImagesJson())) {
                node.setImages(nodeDTO.getImagesJson());
            }
            if (StrUtil.isNotBlank(nodeDTO.getRemark())) {
                node.setRemark(nodeDTO.getRemark());
            }
        }
        
        node.setStatus(1);
        node.setRejectReason(null);
        this.updateById(node);

        return getNodeDetail(id);
    }

    @Override
    public ConstructionNodeDTO rejectNode(Long id, String rejectReason) {
        ConstructionNode node = this.getById(id);
        if (node == null) {
            throw new IllegalArgumentException("节点不存在");
        }
        if (node.getStatus() != 1) {
            throw new IllegalArgumentException("当前节点不是待验收状态");
        }
        if (StrUtil.isBlank(rejectReason)) {
            throw new IllegalArgumentException("请填写驳回原因");
        }

        node.setStatus(3);
        node.setRejectReason(rejectReason);
        this.updateById(node);

        return getNodeDetail(id);
    }

    @Override
    public ConstructionNodeDTO verifyNode(Long id) {
        ConstructionNode node = this.getById(id);
        if (node == null) {
            throw new IllegalArgumentException("节点不存在");
        }
        
        if (node.getStatus() != 1) {
            throw new IllegalArgumentException("当前节点不是待验收状态");
        }
        
        node.setStatus(2);
        node.setVerifyTime(java.time.LocalDateTime.now());
        this.updateById(node);

        AppointmentOrder order = orderMapper.selectById(node.getOrderId());
        if (order != null && order.getStatus() == 1) {
            order.setStatus(2);
            orderMapper.updateById(order);
        }

        return getNodeDetail(id);
    }

    @Override
    public List<ConstructionNodeDTO> getNodesByOrderId(Long orderId) {
        LambdaQueryWrapper<ConstructionNode> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ConstructionNode::getOrderId, orderId);
        wrapper.orderByAsc(ConstructionNode::getNodeStage);

        List<ConstructionNode> nodes = this.list(wrapper);
        return nodes.stream().map(this::convertToDTO).collect(java.util.stream.Collectors.toList());
    }

    private ConstructionNodeDTO getNodeDetail(Long id) {
        ConstructionNode node = this.getById(id);
        if (node == null) {
            throw new IllegalArgumentException("节点不存在");
        }
        return convertToDTO(node);
    }

    private ConstructionNodeDTO convertToDTO(ConstructionNode node) {
        ConstructionNodeDTO dto = new ConstructionNodeDTO();
        BeanUtil.copyProperties(node, dto);
        dto.setNodeStageName(node.getNodeStageName());
        dto.setStatusName(node.getStatusName());
        
        if (StrUtil.isNotBlank(node.getImages())) {
            dto.setImages(JSON.parseObject(node.getImages(), new TypeReference<List<String>>() {}));
        } else {
            dto.setImages(new ArrayList<>());
        }

        AppointmentOrder order = orderMapper.selectById(node.getOrderId());
        if (order != null) {
            dto.setOrderNo(order.getOrderNo());
        }

        return dto;
    }

    @Override
    public void initDefaultNodes(Long orderId) {
        String[] defaultNodes = {"拆除阶段", "水电阶段", "瓦工阶段", "木工阶段", "油漆阶段"};
        
        for (int i = 0; i < defaultNodes.length; i++) {
            ConstructionNode node = new ConstructionNode();
            node.setOrderId(orderId);
            node.setNodeStage(i + 1);
            node.setNodeName(defaultNodes[i]);
            node.setStatus(0);
            this.save(node);
        }
    }
}
