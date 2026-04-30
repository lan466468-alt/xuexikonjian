package com.example.SecondStore.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.SecondStore.config.AuthRequired;
import com.example.SecondStore.entity.Administrator;
import com.example.SecondStore.entity.Commodity;
import com.example.SecondStore.entity.MiddleCount;
import com.example.SecondStore.entity.Orders;
import com.example.SecondStore.entity.Sell;
import com.example.SecondStore.entity.User;
import com.example.SecondStore.entity.vo.OrdersInfo;
import com.example.SecondStore.service.AdministratorService;
import com.example.SecondStore.service.CommodityService;
import com.example.SecondStore.service.MiddleCountService;
import com.example.SecondStore.service.OrderService;
import com.example.SecondStore.service.SellService;
import com.example.SecondStore.service.UserService;
import com.example.SecondStore.util.AuthContextUtil;
import com.example.SecondStore.util.OrderStatusUtil;
import com.example.SecondStore.util.PasswordUtil;
import com.example.SecondStore.util.TokenUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.Serializable;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("admin")
public class AdministratorController extends ApiController {
    private static final Date DISPLAY_ORDER_START_TIME = buildDisplayOrderStartTime();
    private static final int STATUS_PENDING = 0;
    private static final int STATUS_NORMAL = 1;
    private static final int STATUS_DISABLED = 2;
    private static final int STATUS_REJECTED = 3;
    private static final int STATUS_DELETED = 4;

    @Autowired
    private AdministratorService administratorService;
    @Autowired
    private UserService userService;
    @Autowired
    private SellService sellService;
    @Autowired
    private CommodityService commodityService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private MiddleCountService middleCountService;
    @Autowired
    private TokenUtil tokenUtil;

    @GetMapping("{id}")
    @AuthRequired(roles = {"admin"})
    public R selectOne(@PathVariable Serializable id) {
        return success(this.administratorService.getById(id));
    }

    @PostMapping
    @AuthRequired(roles = {"admin"})
    public R insert(@RequestBody Administrator administrator) {
        administrator.setPassword(PasswordUtil.encode(administrator.getPassword()));
        return success(this.administratorService.save(administrator));
    }

    @PostMapping("password")
    @AuthRequired(roles = {"admin"})
    public R changePassword(@RequestBody Map<String, String> payload, HttpServletRequest request) {
        Integer adminId = AuthContextUtil.getUserId(request);
        Administrator current = administratorService.getById(adminId);
        if (current == null) {
            return failed("当前管理员不存在");
        }

        String oldPassword = payload.get("oldPassword");
        String newPassword = payload.get("newPassword");
        if (oldPassword == null || oldPassword.trim().isEmpty() || newPassword == null || newPassword.trim().isEmpty()) {
            return failed("原密码和新密码不能为空");
        }
        if (!PasswordUtil.matches(oldPassword, current.getPassword())) {
            return failed("原密码不正确");
        }
        if (PasswordUtil.matches(newPassword, current.getPassword())) {
            return failed("新密码不能与当前密码一致");
        }

        current.setPassword(PasswordUtil.encode(newPassword));
        return success(administratorService.updateById(current));
    }

    @GetMapping("users")
    @AuthRequired(roles = {"admin"})
    public R fetchUsers(@RequestParam(name = "page", defaultValue = "1") long page,
                        @RequestParam(name = "keyword", required = false) String keyword,
                        @RequestParam(name = "status", required = false) Integer status) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(User::getStatus, STATUS_DELETED);
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(q -> q.like(User::getName, keyword)
                    .or().like(User::getPhone, keyword)
                    .or().like(User::getEmail, keyword));
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getId);
        Page<User> result = userService.page(new Page<>(page, 10), wrapper);
        result.getRecords().forEach(this::maskUser);
        return success(result);
    }

    @GetMapping("user/stats")
    @AuthRequired(roles = {"admin"})
    public R fetchUserStats() {
        Map<String, Long> result = new LinkedHashMap<>();
        result.put("total", Long.valueOf(userService.count(new LambdaQueryWrapper<User>().ne(User::getStatus, STATUS_DELETED))));
        result.put("normal", Long.valueOf(userService.count(new LambdaQueryWrapper<User>().eq(User::getStatus, STATUS_NORMAL))));
        result.put("disabled", Long.valueOf(userService.count(new LambdaQueryWrapper<User>().eq(User::getStatus, STATUS_DISABLED))));
        result.put("pending", Long.valueOf(userService.count(new LambdaQueryWrapper<User>().eq(User::getStatus, STATUS_PENDING))));
        return success(result);
    }

    @GetMapping("user/{id}")
    @AuthRequired(roles = {"admin"})
    public R fetchUserDetail(@PathVariable Integer id) {
        User user = userService.getById(id);
        if (user == null) {
            return failed("用户不存在");
        }
        maskUser(user);
        return success(user);
    }

    @PostMapping("user/enable")
    @AuthRequired(roles = {"admin"})
    public R enableUser(@RequestBody Map<String, Integer> payload) {
        return updateUserStatus(payload.get("id"), STATUS_NORMAL, "账号已恢复");
    }

    @PostMapping("user/disable")
    @AuthRequired(roles = {"admin"})
    public R disableUser(@RequestBody Map<String, Integer> payload) {
        return updateUserStatus(payload.get("id"), STATUS_DISABLED, "账号已禁用");
    }

    @PostMapping("user/reject")
    @AuthRequired(roles = {"admin"})
    public R rejectUser(@RequestBody Map<String, Integer> payload) {
        return updateUserStatus(payload.get("id"), STATUS_REJECTED, "已驳回该用户");
    }

    @PostMapping("user/delete")
    @AuthRequired(roles = {"admin"})
    public R deleteUser(@RequestBody Map<String, Integer> payload) {
        Integer userId = payload.get("id");
        if (userId == null) {
            return failed("缺少用户编号");
        }
        return updateUserStatus(userId, STATUS_DELETED, "账号已移出列表");
    }

    @PostMapping("user/resetPassword")
    @AuthRequired(roles = {"admin"})
    public R resetUserPassword(@RequestBody Map<String, Object> payload) {
        Integer userId = payload.get("id") instanceof Number ? ((Number) payload.get("id")).intValue() : null;
        if (userId == null) {
            return failed("缺少用户编号");
        }
        User user = userService.getById(userId);
        if (user == null) {
            return failed("用户不存在");
        }
        String password = String.valueOf(payload.getOrDefault("password", "123456"));
        user.setPassword(PasswordUtil.encode(password));
        return success(userService.updateById(user));
    }

    @PostMapping("login")
    public R login(@RequestBody Administrator administrator) {
        if ((administrator = administratorService.login(administrator.getName(), administrator.getPassword())) != null) {
            administrator.setPassword(null);
            administrator.setToken(tokenUtil.createToken("admin", administrator.getId()));
            return success(administrator);
        }
        return failed("用户名或密码错误");
    }

    private R updateUserStatus(Integer userId, Integer status, String successMessage) {
        if (userId == null) {
            return failed("缺少用户编号");
        }
        User user = userService.getById(userId);
        if (user == null) {
            return failed("用户不存在");
        }
        user.setStatus(status);
        if (userService.updateById(user)) {
            return success(successMessage);
        }
        return failed("状态更新失败");
    }

    @GetMapping("sellers")
    @AuthRequired(roles = {"admin"})
    public R fetchSellers(@RequestParam(name = "page", defaultValue = "1") long page,
                          @RequestParam(name = "keyword", required = false) String keyword,
                          @RequestParam(name = "status", required = false) Integer status) {
        LambdaQueryWrapper<Sell> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(Sell::getStatus, STATUS_DELETED);
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(q -> q.like(Sell::getName, keyword)
                    .or().like(Sell::getPhone, keyword));
        }
        if (status != null) {
            wrapper.eq(Sell::getStatus, status);
        }
        wrapper.orderByDesc(Sell::getId);
        Page<Sell> result = sellService.page(new Page<>(page, 10), wrapper);
        result.getRecords().forEach(this::maskSeller);
        return success(result);
    }

    @GetMapping("seller/stats")
    @AuthRequired(roles = {"admin"})
    public R fetchSellerStats() {
        Map<String, Long> result = new LinkedHashMap<>();
        result.put("total", Long.valueOf(sellService.count(new LambdaQueryWrapper<Sell>().ne(Sell::getStatus, STATUS_DELETED))));
        result.put("normal", Long.valueOf(sellService.count(new LambdaQueryWrapper<Sell>().eq(Sell::getStatus, STATUS_NORMAL))));
        result.put("disabled", Long.valueOf(sellService.count(new LambdaQueryWrapper<Sell>().eq(Sell::getStatus, STATUS_DISABLED))));
        result.put("pending", Long.valueOf(sellService.count(new LambdaQueryWrapper<Sell>().eq(Sell::getStatus, STATUS_PENDING))));
        return success(result);
    }

    @GetMapping("seller/{id}")
    @AuthRequired(roles = {"admin"})
    public R fetchSellerDetail(@PathVariable Integer id) {
        Sell seller = sellService.getById(id);
        if (seller == null) {
            return failed("商家不存在");
        }
        maskSeller(seller);
        return success(seller);
    }

    @PostMapping("seller/enable")
    @AuthRequired(roles = {"admin"})
    public R enableSeller(@RequestBody Map<String, Integer> payload) {
        return updateSellerStatus(payload.get("id"), STATUS_NORMAL, "商家账号已恢复");
    }

    @PostMapping("seller/disable")
    @AuthRequired(roles = {"admin"})
    public R disableSeller(@RequestBody Map<String, Integer> payload) {
        return updateSellerStatus(payload.get("id"), STATUS_DISABLED, "商家账号已禁用");
    }

    @PostMapping("seller/reject")
    @AuthRequired(roles = {"admin"})
    public R rejectSeller(@RequestBody Map<String, Integer> payload) {
        return updateSellerStatus(payload.get("id"), STATUS_REJECTED, "已驳回该商家");
    }

    @PostMapping("seller/delete")
    @AuthRequired(roles = {"admin"})
    public R deleteSeller(@RequestBody Map<String, Integer> payload) {
        Integer sellerId = payload.get("id");
        if (sellerId == null) {
            return failed("缺少商家编号");
        }
        return updateSellerStatus(sellerId, STATUS_DELETED, "商家账号已移出列表");
    }

    @PostMapping("seller/resetPassword")
    @AuthRequired(roles = {"admin"})
    public R resetSellerPassword(@RequestBody Map<String, Object> payload) {
        Integer sellerId = payload.get("id") instanceof Number ? ((Number) payload.get("id")).intValue() : null;
        if (sellerId == null) {
            return failed("缺少商家编号");
        }
        Sell seller = sellService.getById(sellerId);
        if (seller == null) {
            return failed("商家不存在");
        }
        String password = String.valueOf(payload.getOrDefault("password", "123456"));
        seller.setPassword(PasswordUtil.encode(password));
        return success(sellService.updateById(seller));
    }

    @GetMapping("commodities")
    @AuthRequired(roles = {"admin"})
    public R fetchCommodities(@RequestParam(name = "page", defaultValue = "1") long page,
                              @RequestParam(name = "keyword", required = false) String keyword,
                              @RequestParam(name = "status", required = false) Integer status) {
        LambdaQueryWrapper<Commodity> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(q -> q.like(Commodity::getName, keyword)
                    .or().like(Commodity::getShopName, keyword));
        }
        if (status != null) {
            wrapper.eq(Commodity::getStatus, status);
        }
        wrapper.orderByDesc(Commodity::getId);
        return success(commodityService.page(new Page<>(page, 10), wrapper));
    }

    @GetMapping("commodity/stats")
    @AuthRequired(roles = {"admin"})
    public R fetchCommodityStats() {
        Map<String, Long> result = new LinkedHashMap<>();
        result.put("total", Long.valueOf(commodityService.count()));
        result.put("pending", Long.valueOf(commodityService.count(new LambdaQueryWrapper<Commodity>().eq(Commodity::getStatus, 0))));
        result.put("onSale", Long.valueOf(commodityService.count(new LambdaQueryWrapper<Commodity>().eq(Commodity::getStatus, 1))));
        result.put("locked", Long.valueOf(commodityService.count(new LambdaQueryWrapper<Commodity>().eq(Commodity::getStatus, 2))));
        result.put("offShelf", Long.valueOf(commodityService.count(new LambdaQueryWrapper<Commodity>().eq(Commodity::getStatus, 3))));
        return success(result);
    }

    @GetMapping("commodity/{id}")
    @AuthRequired(roles = {"admin"})
    public R fetchCommodityDetail(@PathVariable Integer id) {
        Commodity commodity = commodityService.getById(id);
        if (commodity == null) {
            return failed("商品不存在");
        }
        return success(commodity);
    }

    @PostMapping("commodity/approve")
    @AuthRequired(roles = {"admin"})
    public R approveCommodity(@RequestBody Map<String, Integer> payload) {
        return updateCommodityStatus(payload.get("id"), 1, "商品已通过审核");
    }

    @PostMapping("commodity/reject")
    @AuthRequired(roles = {"admin"})
    public R rejectCommodity(@RequestBody Map<String, Integer> payload) {
        return updateCommodityStatus(payload.get("id"), 3, "商品已驳回并下架");
    }

    @PostMapping("commodity/offShelf")
    @AuthRequired(roles = {"admin"})
    public R offShelfCommodity(@RequestBody Map<String, Integer> payload) {
        return updateCommodityStatus(payload.get("id"), 3, "商品已强制下架");
    }

    @PostMapping("commodity/enable")
    @AuthRequired(roles = {"admin"})
    public R enableCommodity(@RequestBody Map<String, Integer> payload) {
        return updateCommodityStatus(payload.get("id"), 1, "商品已恢复上架");
    }

    @PostMapping("commodity/delete")
    @AuthRequired(roles = {"admin"})
    public R deleteCommodity(@RequestBody Map<String, Integer> payload) {
        Integer commodityId = payload.get("id");
        if (commodityId == null) {
            return failed("缺少商品编号");
        }
        return success(commodityService.removeById(commodityId));
    }

    @GetMapping("orders")
    @AuthRequired(roles = {"admin"})
    public R fetchOrders(@RequestParam(name = "page", defaultValue = "1") long page,
                         @RequestParam(name = "keyword", required = false) String keyword,
                         @RequestParam(name = "status", required = false) Integer status) {
        return success(orderService.pageForAdmin(new Page<>(page, 10), keyword, status));
    }

    @GetMapping("order/stats")
    @AuthRequired(roles = {"admin"})
    public R fetchOrderStats() {
        Map<String, Long> result = new LinkedHashMap<>();
        result.put("total", Long.valueOf(orderService.count(buildDisplayOrderWrapper(null))));
        result.put("pendingPayment", Long.valueOf(orderService.count(buildDisplayOrderWrapper(OrderStatusUtil.PENDING_PAYMENT))));
        result.put("pendingShipment", Long.valueOf(orderService.count(buildDisplayOrderWrapper(OrderStatusUtil.PENDING_SHIPMENT))));
        result.put("completed", Long.valueOf(orderService.count(buildDisplayOrderWrapper(OrderStatusUtil.COMPLETED))));
        result.put("returnReviewing", Long.valueOf(orderService.count(buildDisplayOrderWrapper(OrderStatusUtil.RETURN_REVIEWING))));
        result.put("canceled", Long.valueOf(orderService.count(buildDisplayOrderWrapper(OrderStatusUtil.CANCELED))));
        return success(result);
    }

    @GetMapping("order/{id}")
    @AuthRequired(roles = {"admin"})
    public R fetchOrderDetail(@PathVariable Integer id) {
        OrdersInfo order = orderService.getDetailForAdmin(id);
        if (order == null) {
            return failed("订单不存在");
        }
        return success(order);
    }

    @PostMapping("order/cancel")
    @AuthRequired(roles = {"admin"})
    public R cancelOrder(@RequestBody Map<String, Integer> payload) {
        Integer orderId = payload.get("id");
        if (orderId == null) {
            return failed("缺少订单编号");
        }
        Orders order = orderService.getById(orderId);
        if (order == null) {
            return failed("订单不存在");
        }
        if (order.getStatus() == null || order.getStatus() != OrderStatusUtil.PENDING_PAYMENT) {
            return failed("仅待支付订单支持强制取消");
        }

        restoreInventory(order);
        order.setStatus(OrderStatusUtil.CANCELED);
        order.setEndTime(new Date());
        return success(orderService.updateById(order));
    }

    @PostMapping("order/refund")
    @AuthRequired(roles = {"admin"})
    public R refundOrder(@RequestBody Map<String, Integer> payload) {
        Integer orderId = payload.get("id");
        if (orderId == null) {
            return failed("缺少订单编号");
        }
        Orders order = orderService.getById(orderId);
        if (order == null) {
            return failed("订单不存在");
        }
        if (order.getStatus() == null || order.getStatus() != OrderStatusUtil.RETURN_REVIEWING) {
            return failed("仅退款审核中的订单可以直接退款");
        }

        processRefund(order);
        restoreInventory(order);
        order.setStatus(OrderStatusUtil.REFUNDED);
        order.setEndTime(new Date());
        return success(orderService.updateById(order));
    }

    private void maskUser(User user) {
        if (user != null) {
            user.setPassword(null);
        }
    }

    private R updateSellerStatus(Integer sellerId, Integer status, String successMessage) {
        if (sellerId == null) {
            return failed("缺少商家编号");
        }
        Sell seller = sellService.getById(sellerId);
        if (seller == null) {
            return failed("商家不存在");
        }
        seller.setStatus(status);
        if (sellService.updateById(seller)) {
            return success(successMessage);
        }
        return failed("状态更新失败");
    }

    private void maskSeller(Sell seller) {
        if (seller != null) {
            seller.setPassword(null);
        }
    }

    private R updateCommodityStatus(Integer commodityId, Integer status, String successMessage) {
        if (commodityId == null) {
            return failed("缺少商品编号");
        }
        Commodity commodity = commodityService.getById(commodityId);
        if (commodity == null) {
            return failed("商品不存在");
        }
        commodity.setStatus(status);
        if (commodityService.updateById(commodity)) {
            return success(successMessage);
        }
        return failed("商品状态更新失败");
    }

    private void restoreInventory(Orders order) {
        Commodity commodity = commodityService.getById(order.getCommodityId());
        if (commodity != null) {
            commodity.setInventory(commodity.getInventory() + order.getQuantity());
            commodityService.updateById(commodity);
        }
    }

    private void processRefund(Orders order) {
        MiddleCount middleCount = middleCountService.getMiddleCountByOrderId(order.getId());
        if (middleCount == null) {
            return;
        }
        User user = userService.getById(order.getUserId());
        if (user != null) {
            user.setWallet(user.getWallet() + middleCount.getAmount());
            userService.updateById(user);
        }
        middleCountService.removeById(middleCount.getId());
    }

    private LambdaQueryWrapper<Orders> buildDisplayOrderWrapper(Integer status) {
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<Orders>()
                .ge(Orders::getCreatTime, DISPLAY_ORDER_START_TIME)
                .le(Orders::getCreatTime, new Date())
                .and(q -> q.isNull(Orders::getEndTime)
                        .or()
                        .ge(Orders::getEndTime, DISPLAY_ORDER_START_TIME)
                        .le(Orders::getEndTime, new Date()));
        if (status != null) {
            wrapper.eq(Orders::getStatus, status);
        }
        return wrapper;
    }

    private static Date buildDisplayOrderStartTime() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(2022, Calendar.JANUARY, 1, 0, 0, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }
}
