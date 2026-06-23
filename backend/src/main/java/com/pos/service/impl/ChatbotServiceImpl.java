package com.pos.service.impl;

import com.pos.entity.MemberPoints;
import com.pos.service.ChatbotService;
import com.pos.service.MemberPointsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChatbotServiceImpl implements ChatbotService {

    @Autowired
    private MemberPointsService memberPointsService;

    @Override
    public Map<String, Object> processMessage(String message, Long subscriberId) {
        String normalizedMessage = message.toLowerCase().trim();

        Map<String, Object> response = new HashMap<>();
        response.put("type", "text");

        if (containsAny(normalizedMessage, "你好", "您好", "hello", "hi")) {
            response.put("content", "您好！我是邮局报刊订阅系统的智能客服。请问有什么可以帮您的？\n\n您可以问我：\n• 如何订阅报刊？\n• 查询积分\n• 查询订单状态\n• 配送时间");
            return response;
        }

        if (containsAny(normalizedMessage, "订阅", "怎么订阅", "如何订阅")) {
            response.put("content", "订阅报刊非常简单！请按以下步骤操作：\n\n1. 进入「订阅管理」页面\n2. 选择或新建订阅者\n3. 设置订阅周期（起始日期和结束日期）\n4. 添加要订阅的报刊/杂志\n5. 选择付款方式\n6. 点击「确认订阅并付款」\n\n如有其他问题，请继续问我！");
            return response;
        }

        if (containsAny(normalizedMessage, "积分", "我的积分")) {
            if (subscriberId != null) {
                MemberPoints memberPoints = memberPointsService.createOrGet(subscriberId);
                response.put("content", String.format("您当前的可用积分为：%d 分\n会员等级：%s\n会员折扣：%d%%\n累计消费：¥%.2f",
                        memberPoints.getPoints(),
                        memberPoints.getLevelName(),
                        memberPoints.getDiscount(),
                        memberPoints.getTotalSpent()));
            } else {
                response.put("content", "请先登录或选择订阅者后再查询积分。");
            }
            return response;
        }

        if (containsAny(normalizedMessage, "折扣", "优惠")) {
            response.put("content", "我们的会员折扣规则如下：\n\n• 普通会员：无折扣\n• 银卡会员（累计消费满1000元）：95折\n• 金卡会员（累计消费满2000元）：9折\n• 钻石会员（累计消费满5000元）：85折\n\n会员等级根据累计消费自动升级！");
            return response;
        }

        if (containsAny(normalizedMessage, "配送", "投递", "多久送到")) {
            response.put("content", "报刊配送时间说明：\n\n• 日报：每日早上6:00-8:00投递\n• 周报：每周一早上投递\n• 月刊：每月1号投递\n\n如遇节假日，投递时间可能会有所调整。您可以在「配送管理」页面查看实时配送进度。");
            return response;
        }

        if (containsAny(normalizedMessage, "订单", "我的订单", "查询订单")) {
            response.put("content", "您可以在「订单管理」页面查看所有订单信息，包括：\n\n• 订单状态\n• 订阅明细\n• 付款记录\n• 配送信息\n\n点击订单列表中的订单号可以查看详细信息。");
            return response;
        }

        if (containsAny(normalizedMessage, "报刊", "杂志", "有什么")) {
            response.put("content", "我们提供多种报刊杂志订阅服务，包括：\n\n📰 日报类：人民日报、参考消息等\n📚 周刊类：三联生活周刊、南方周末等\n📖 月刊类：读者、中国国家地理等\n\n您可以在「报刊管理」页面浏览全部可用报刊。");
            return response;
        }

        if (containsAny(normalizedMessage, "付款", "支付", "怎么付钱")) {
            response.put("content", "我们支持多种付款方式：\n\n• 现金支付\n• 银行转账\n• 支票支付\n\n在订阅页面选择您偏好的付款方式即可完成支付。会员积分可以兑换优惠券！");
            return response;
        }

        if (containsAny(normalizedMessage, "联系", "客服", "人工")) {
            response.put("content", "如需人工服务，请拨打客服热线：400-888-8888\n服务时间：周一至周日 8:00-20:00\n\n或者您也可以继续向我提问，我会尽力为您解答！");
            return response;
        }

        if (containsAny(normalizedMessage, "谢谢", "感谢", "thanks")) {
            response.put("content", "不客气！很高兴能帮到您。如果还有其他问题，请随时问我。");
            return response;
        }

        response.put("content", "抱歉，我暂时无法理解您的问题。您可以尝试问我以下问题：\n\n• 如何订阅报刊？\n• 查询我的积分\n• 配送时间是什么时候？\n• 会员有什么折扣？\n\n如需人工服务，请拨打客服热线：400-888-8888");
        return response;
    }

    @Override
    public List<Map<String, String>> getFrequentlyAskedQuestions() {
        List<Map<String, String>> faqs = new ArrayList<>();

        Map<String, String> faq1 = new HashMap<>();
        faq1.put("question", "如何订阅报刊？");
        faq1.put("answer", "进入订阅管理页面，选择订阅者，设置订阅周期，添加报刊，选择付款方式，点击确认订阅即可。");
        faqs.add(faq1);

        Map<String, String> faq2 = new HashMap<>();
        faq2.put("question", "会员有什么优惠？");
        faq2.put("answer", "银卡会员95折，金卡会员9折，钻石会员85折。消费越多，折扣越大！");
        faqs.add(faq2);

        Map<String, String> faq3 = new HashMap<>();
        faq3.put("question", "积分怎么获得？");
        faq3.put("answer", "每消费1元可获得1积分，积分可以兑换优惠券或免费订阅天数。");
        faqs.add(faq3);

        Map<String, String> faq4 = new HashMap<>();
        faq4.put("question", "报刊什么时候投递？");
        faq4.put("answer", "日报每日6:00-8:00投递，周报每周一投递，月刊每月1号投递。");
        faqs.add(faq4);

        Map<String, String> faq5 = new HashMap<>();
        faq5.put("question", "如何查询订单？");
        faq5.put("answer", "在订单管理页面可以查看所有订单状态、订阅明细和配送信息。");
        faqs.add(faq5);

        return faqs;
    }

    private boolean containsAny(String str, String... keywords) {
        for (String keyword : keywords) {
            if (str.contains(keyword)) {
                return true;
            }
        }
        return false;
    }
}