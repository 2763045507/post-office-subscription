package com.pos.controller.customer;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pos.common.Result;
import com.pos.dto.OrderCreateDTO;
import com.pos.entity.Publication;
import com.pos.entity.Subscriber;
import com.pos.service.PublicationService;
import com.pos.service.SubscriberService;
import com.pos.service.SubscriptionOrderService;
import com.pos.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 客户服务子系统
 */
@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final PublicationService publicationService;
    private final SubscriberService subscriberService;
    private final SubscriptionOrderService orderService;

    // ===== 订阅模块 =====

    /**
     * 创建订阅订单（含收费确认）
     */
    @PostMapping("/subscribe")
    public Result<OrderVO> subscribe(@Valid @RequestBody OrderCreateDTO dto) {
        OrderVO order = orderService.createOrder(dto);
        return Result.ok(order);
    }

    // ===== 顾客事务处理 =====

    /**
     * 查询报刊杂志（支持名称/类型/刊号搜索）
     */
    @GetMapping("/publications")
    public Result<IPage<Publication>> queryPublications(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        LambdaQueryWrapper<Publication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Publication::getStatus, "ACTIVE");
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Publication::getType, type);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Publication::getName, keyword)
                    .or().like(Publication::getIssnCn, keyword));
        }
        wrapper.orderByAsc(Publication::getName);
        IPage<Publication> result = publicationService.page(new Page<>(page, size), wrapper);
        return Result.ok(result);
    }

    /**
     * 查看报刊杂志详情（费用、发行日等）
     */
    @GetMapping("/publications/{id}")
    public Result<Publication> getPublication(@PathVariable Long id) {
        Publication pub = publicationService.getById(id);
        if (pub == null) {
            return Result.notFound("报刊/杂志不存在");
        }
        return Result.ok(pub);
    }

    /**
     * 查询订阅者的订阅情况
     */
    @GetMapping("/subscribers/{id}/subscriptions")
    public Result<List<OrderVO>> getSubscriberOrders(@PathVariable Long id) {
        Subscriber subscriber = subscriberService.getById(id);
        if (subscriber == null) {
            return Result.notFound("订阅者不存在");
        }
        List<OrderVO> orders = orderService.getSubscriberOrders(id);
        return Result.ok(orders);
    }

    /**
     * 查询订阅者信息
     */
    @GetMapping("/subscribers/search")
    public Result<List<Subscriber>> searchSubscribers(@RequestParam String keyword) {
        LambdaQueryWrapper<Subscriber> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(Subscriber::getName, keyword)
                .or().like(Subscriber::getPhone, keyword);
        List<Subscriber> list = subscriberService.list(wrapper);
        return Result.ok(list);
    }
}
