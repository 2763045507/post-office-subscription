package com.pos.controller.data;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pos.common.PageResult;
import com.pos.common.Result;
import com.pos.entity.Publication;
import com.pos.entity.Publisher;
import com.pos.entity.Subscriber;
import com.pos.service.PublicationService;
import com.pos.service.PublisherService;
import com.pos.service.SubscriberService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 原始数据管理子系统
 */
@RestController
@RequestMapping("/api/data")
@RequiredArgsConstructor
public class DataController {

    private final PublicationService publicationService;
    private final PublisherService publisherService;
    private final SubscriberService subscriberService;

    // ===== 报刊/杂志信息维护 =====

    @GetMapping("/publications")
    public Result<PageResult<Publication>> listPublications(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        LambdaQueryWrapper<Publication> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Publication::getName, keyword)
                    .or().like(Publication::getIssnCn, keyword));
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Publication::getType, type);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Publication::getStatus, status);
        }
        wrapper.orderByDesc(Publication::getCreatedAt);
        IPage<Publication> result = publicationService.page(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(result));
    }

    @GetMapping("/publications/{id}")
    public Result<Publication> getPublication(@PathVariable Long id) {
        Publication pub = publicationService.getById(id);
        if (pub == null) {
            return Result.notFound("报刊/杂志不存在");
        }
        return Result.ok(pub);
    }

    @PostMapping("/publications")
    public Result<Publication> createPublication(@RequestBody Publication publication) {
        publication.setStatus("ACTIVE");
        publicationService.save(publication);
        return Result.ok(publication);
    }

    @PutMapping("/publications/{id}")
    public Result<Publication> updatePublication(@PathVariable Long id, @RequestBody Publication publication) {
        Publication existing = publicationService.getById(id);
        if (existing == null) {
            return Result.notFound("报刊/杂志不存在");
        }
        publication.setId(id);
        publicationService.updateById(publication);
        return Result.ok(publication);
    }

    @DeleteMapping("/publications/{id}")
    public Result<Void> deletePublication(@PathVariable Long id) {
        Publication existing = publicationService.getById(id);
        if (existing == null) {
            return Result.notFound("报刊/杂志不存在");
        }
        // 软删除：设为停用状态
        existing.setStatus("INACTIVE");
        publicationService.updateById(existing);
        return Result.ok();
    }

    // ===== 报社/杂志社信息维护 =====

    @GetMapping("/publishers")
    public Result<PageResult<Publisher>> listPublishers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        LambdaQueryWrapper<Publisher> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Publisher::getName, keyword);
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Publisher::getType, type);
        }
        wrapper.orderByDesc(Publisher::getCreatedAt);
        IPage<Publisher> result = publisherService.page(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(result));
    }

    @GetMapping("/publishers/{id}")
    public Result<Publisher> getPublisher(@PathVariable Long id) {
        Publisher pub = publisherService.getById(id);
        if (pub == null) {
            return Result.notFound("报社/杂志社不存在");
        }
        return Result.ok(pub);
    }

    @PostMapping("/publishers")
    public Result<Publisher> createPublisher(@RequestBody Publisher publisher) {
        publisherService.save(publisher);
        return Result.ok(publisher);
    }

    @PutMapping("/publishers/{id}")
    public Result<Publisher> updatePublisher(@PathVariable Long id, @RequestBody Publisher publisher) {
        Publisher existing = publisherService.getById(id);
        if (existing == null) {
            return Result.notFound("报社/杂志社不存在");
        }
        publisher.setId(id);
        publisherService.updateById(publisher);
        return Result.ok(publisher);
    }

    @DeleteMapping("/publishers/{id}")
    public Result<Void> deletePublisher(@PathVariable Long id) {
        publisherService.removeById(id);
        return Result.ok();
    }

    // ===== 订阅者管理（数据维护用） =====

    @GetMapping("/subscribers")
    public Result<PageResult<Subscriber>> listSubscribers(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        LambdaQueryWrapper<Subscriber> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Subscriber::getName, keyword)
                    .or().like(Subscriber::getPhone, keyword));
        }
        wrapper.orderByDesc(Subscriber::getCreatedAt);
        IPage<Subscriber> result = subscriberService.page(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(result));
    }

    @PostMapping("/subscribers")
    public Result<Subscriber> createSubscriber(@RequestBody Subscriber subscriber) {
        subscriberService.save(subscriber);
        return Result.ok(subscriber);
    }

    @PutMapping("/subscribers/{id}")
    public Result<Subscriber> updateSubscriber(@PathVariable Long id, @RequestBody Subscriber subscriber) {
        Subscriber existing = subscriberService.getById(id);
        if (existing == null) {
            return Result.notFound("订阅者不存在");
        }
        subscriber.setId(id);
        subscriberService.updateById(subscriber);
        return Result.ok(subscriber);
    }
}
