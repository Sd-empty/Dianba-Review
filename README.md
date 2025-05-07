# 13th_group 项目

这是一个前后端分离的Web应用项目。

## 项目结构

- `backend/` - Spring Boot后端项目
- `frontend/` - Vue.js前端项目

## 后端部分

## 一、架构层级与核心模块

### 1. **实体层（Entity）**
| 文件                  | 核心字段与功能                                                                 |
|-----------------------|------------------------------------------------------------------------------|
| `Order.java`          | 订单ID、用户ID、套餐ID、优惠券ID（可选）、订单金额、下单时间、状态           |
| `Voucher.java`        | 券码ID（16位唯一数字）、订单ID、二维码内容、使用状态、有效期                 |
| `DealPackage.java`    | 套餐ID、商户ID、标题、价格、描述、销量（后端维护）、适用门店（用于校验）     |
| `Coupon.java`         | 优惠券模板：类型（满减/折扣/固定金额）、标题、使用门槛、最大抵扣金额、失效时间等 |
| `UserCoupon.java`     | 用户券关系表：用户ID、券ID、领取时间、使用状态                               |
| `Merchant.java`       | 商户ID、名称、门店地址（仅后端校验使用，不暴露给前端）                       |

---

### 2. **仓库层（Repository）**
| 文件                       | 核心方法与功能                                                                 |
|----------------------------|------------------------------------------------------------------------------|
| `OrderRepository.java`     | `save()`保存订单、`findByUserId()`查询用户订单列表                            |
| `VoucherRepository.java`   | `generateUniqueCode()`生成唯一券码、`findByOrderId()`查询券码详情            |
| `DealPackageRepository.java` | `findById()`校验套餐有效性、`increaseSales()`更新销量                        |
| `UserCouponRepository.java` | `findAvailableCoupons()`查询用户可用券、`markAsUsed()`标记券为已使用         |

---

### 3. **服务层（Service）**
| 文件                    | 核心方法与业务逻辑                                                           |
|-------------------------|------------------------------------------------------------------------------|
| `OrderService.java`     | - `createOrder()`：校验用户登录 → 应用优惠券 → 生成订单和券码 → 发布事件     |
| `CouponService.java`    | - `claimNewUserCoupon()`：发放新人券（校验总量和限领数）                     |
| `DealPackageService.java` | - `increaseSales()`：通过事件监听更新套餐销量                               |
| `VoucherService.java`   | - `generateVoucher()`：生成16位唯一券码及二维码（调用第三方库）              |

---

### 4. **Controller层（API接口）**
| 文件                   | API设计                                                                      |
|------------------------|------------------------------------------------------------------------------|
| `OrderController.java` | - `POST /orders`：提交订单（需登录）<br>- `GET /orders/{id}`：查看订单详情   |
| `CouponController.java` | - `POST /coupons/claim`：领取新人券（指定类型）<br>- `GET /coupons/my`：用户卡包 |
| `VoucherController.java` | - `GET /vouchers/{orderId}`：获取券码及二维码（需订单归属校验）             |
| `DealPackageController.java` | - `GET /deal-packages/{id}`：获取套餐最新销量（供前端同步）               |

---

### 5. **新增业务模块**
#### 策略模式（`strategy`包）
| 文件                       | 功能                                                                         |
|----------------------------|------------------------------------------------------------------------------|
| `CouponStrategy`接口       | 定义`calculateDiscount(Order order)`方法                                     |
| `FixedAmountStrategy`      | 实现满减逻辑（如满100减20）                                                 |
| `DiscountStrategy`         | 实现折扣逻辑（如整单9折）                                                   |
| `FixedPriceStrategy`       | 实现固定金额逻辑（如0.1元秒杀券）                                           |

#### 校验链（`validation`包）
| 文件                          | 校验规则                                                                     |
|-------------------------------|------------------------------------------------------------------------------|
| `CouponValidator`接口         | 定义`validate(Coupon coupon, Order order)`方法                               |
| `ExpirationValidator`         | 校验优惠券是否过期                                                           |
| `ThresholdValidator`          | 校验订单金额是否满足使用门槛（如满100元可用）                                |
| `ApplicabilityValidator`      | 校验适用条件（如门店或品类匹配）                                             |

#### 事件机制（`event`包）
| 文件                       | 功能                                                                         |
|----------------------------|------------------------------------------------------------------------------|
| `OrderCreatedEvent`        | 订单创建成功后发布的事件（携带订单ID）                                       |
| `SalesUpdateListener`      | 监听事件 → 调用`DealPackageService.increaseSales()`更新销量                  |
| `CouponStatusListener`     | 监听事件 → 调用`UserCouponRepository.markAsUsed()`标记券已使用               |

---

## 二、关键流程说明

### 1. **用户下单流程**

1. 前端提交套餐ID和优惠券ID → `POST /orders`
2. 后端校验用户登录状态 → 调用校验链验证优惠券有效性
3. 策略模式计算抵扣金额 → 生成订单和券码
4. 发布`OrderCreatedEvent` → 监听器更新销量和券状态
5. 返回订单ID → 前端跳转至券码页（`GET /vouchers/{orderId}`）

### 2. 数据协同设计（商户与套餐）
前端职责：

存储并展示商户静态信息（名称、地址、套餐描述等）。

调用GET /deal-packages/{id}获取后端维护的销量数据。

后端职责：

维护套餐核心数据（销量、适用门店），确保下单时校验有效性。

通过事件机制保证销量更新的原子性。

## 三、测试设计

1. 单元测试重点
   模块	测试场景
   CouponService	- 新人券发放总量限制
- 同一用户重复领取同一券的拦截
  OrderService	- 未使用优惠券时订单金额正确性
- 使用不同类型券时的抵扣计算准确性
  CouponValidator	- 过期券阻断后续校验
- 适用门店不匹配时的错误返回
2. 集成测试重点
   场景	验证目标
   完整下单流程	从POST /orders到GET /vouchers/{orderId}的端到端数据一致性
   销量同步	下单后调用GET /deal-packages/{id}返回的销量是否+1
   权限控制	未登录用户访问敏感接口（如领取券、下单）返回401

### 四、架构优势总结
职责清晰

前端负责展示，后端专注核心逻辑（订单、券码、销量）。

扩展性强

策略模式支持新增优惠券类型，校验链可灵活添加新规则。

数据安全

销量、券码等关键数据由后端管理，避免前端篡改。

解耦设计

事件机制分离订单创建与后续操作（如更新销量），降低模块耦合。


# 后端架构设计文档（最终版）

---

## 一、四个设计困境的解决方案

| 困境                  | 设计模式           | 实现方式                                                                 | 对应代码模块                                                                 |
|-----------------------|--------------------|--------------------------------------------------------------------------|------------------------------------------------------------------------------|
| **订单通知**          | **观察者模式**     | 订单创建后发布`OrderCreatedEvent`，其他模块通过监听器异步处理后续逻辑     | `event`包（`OrderCreatedEvent`、`SalesUpdateListener`、`CouponStatusListener`） |
| **优惠券多样性处理**  | **策略模式**       | 定义`CouponStrategy`接口，不同优惠券类型实现独立策略类                    | `strategy`包（`FixedAmountStrategy`、`DiscountStrategy`、`FixedPriceStrategy`） |
| **优惠券构造**        | **建造者模式**     | 使用`CouponBuilder`链式设置字段，确保必填项和条件约束                     | `Coupon.java`中内嵌`CouponBuilder`类                                         |
| **优惠券校验**        | **责任链模式**     | 校验规则拆分为独立`CouponValidator`，按顺序执行，失败则中断                | `validation`包（`ExpirationValidator`、`ThresholdValidator`等）               |

---

## 二、后端需求与实现对照表

| 评分项（后端相关）                | 实现路径                                                                                     |
|-----------------------------------|--------------------------------------------------------------------------------------------|
| **【设计模式】解决困境1-订单通知** | 事件机制：订单创建后触发`OrderCreatedEvent`，监听器更新销量和券状态                          |
| **【设计模式】解决困境2-多样的优惠券** | 策略模式：`CouponStrategy`接口 + 具体策略类，动态计算抵扣金额                                |
| **【设计模式】解决困境3-构造优惠券** | 建造者模式：`CouponBuilder`支持链式调用，强制设置必填字段（如标题、类型）                     |
| **【设计模式】解决困境4-优惠券校验** | 责任链模式：校验器按顺序执行，支持灵活扩展新规则（如新增`MemberOnlyValidator`）               |
| **【优惠券】优惠券定义与属性**    | `Coupon.java`实体包含所有属性字段（标题、类型、门槛、最大抵扣金额等）                         |
| **【优惠券】优惠券使用规则**      | 校验链实现：过期、门槛、适用性校验；策略模式实现金额计算                                      |
| **【优惠券】新用户优惠券发放**    | `CouponService.claimNewUserCoupon()`方法校验用户是否首次下单，并限制发放总量和每人限领数       |
| **【套餐券码】券码生成**          | `VoucherService.generateVoucher()`生成唯一16位数字，并调用`QRCodeUtil`生成二维码              |
| **【订单展示】订单查询入口**      | `OrderController`提供`GET /orders`接口，查询用户历史订单                                      |
| **【用户管理】切换用户**          | `AuthController`处理登录/注册，`User`实体关联订单和优惠券数据                                 |
| **【下单功能】销量+1**            | `SalesUpdateListener`监听订单事件，调用`DealPackageService.increaseSales()`更新销量           |

---

## 三、补充实现细节

### 1. 新用户优惠券发放逻辑
- **代码路径**：`CouponService.java`
  ```java
  public void claimNewUserCoupon(User user, CouponType type) {
    if (user.hasOrdered()) throw new IllegalStateException("非新用户");
    CouponTemplate template = couponRepository.findByType(type);
    // 校验总量和每人限领
    userCouponRepository.save(new UserCoupon(user.getId(), template.getId()));
  }
### 2. 订单查询功能
API设计：

```java
@GetMapping("/orders")
@PreAuthorize("isAuthenticated()")
public Response<List<Order>> getOrders(@AuthenticationPrincipal User user) {
  return orderService.findByUserId(user.getId());
}
```
### 3. 建造者模式示例（优惠券构造）
代码路径：`Coupon.java`

```java
public class Coupon {
  private String title;
  private CouponType type;
  private BigDecimal threshold;
  // 其他字段...
  
  public static class CouponBuilder {
    private Coupon coupon = new Coupon();
    
    public CouponBuilder setTitle(String title) { ... }
    public CouponBuilder setType(CouponType type) { ... }
    // 必填字段强制设置
    public Coupon build() {
      if (coupon.title == null || coupon.type == null) 
        throw new IllegalArgumentException("缺少必填字段");
      return coupon;
    }
  }
}
```
## 四、未覆盖需求说明
评分项	原因
【页面展示】相关项	前端职责：商户详情页、套餐详情页的渲染由前端实现，后端仅提供数据接口
【Git】规范	需在开发过程中手动维护分支和提交记录
## 五、最终架构图
┌───────────────┐       ┌───────────────┐
│   Controller  │ ← HTTP → 前端
└───────┬───────┘       └───────────────┘
│
↓ 调用
┌───────────────┐
│    Service    │ ← 策略模式（优惠券计算）
└───────┬───────┘
│
↓ 发布事件
┌───────────────┐
│     Event     │ → 监听器更新销量/券状态
└───────┬───────┘
│
↓ 持久化
┌───────────────┐
│  Repository   │
└───────────────┘
总结：后端核心模块与设计模式已覆盖所有需求，前端展示部分需协同实现。

## 前端部分

以下为前端代码结构：

- src/
    - assets/
        - css/
            - style.css
    - components/
        - 各种Vue组件
    - views/
        - Home.vue
        - Login.vue
        - Register.vue
    - router/
        - index.js
    - App.vue
    - main.js

## 开发指南

### 后端开发

```bash
cd backend
./mvnw spring-boot:run
```