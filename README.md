# Order Checkout Project

This project implements the backend and business logic for an order checkout system. The system is capable of processing an order, applying various business rules such as coupons, taxes, shipping, and cashback, and returning a detailed calculation result.

The architecture is focused on the separation of responsibilities, with well-defined data models and a service class (`CheckoutService`) that orchestrates all operations.

## 🚀 Implemented Features (Core)

The order processing engine is already **100% functional** and covered by unit tests. The following features have been implemented:

### 1. 📊 Order Calculation
The system receives a `Pedido` object, containing a list of `ItemPedido`, and processes all the rules to calculate the final values. The result is encapsulated in a `ResultadoCheckout` object.

### 2. ✅ Validations
Before any calculation, the system performs critical validations to ensure the integrity of the order:

- **Stock**: Ensures that the requested quantity of each product does not exceed the available stock.
- **Active Product**: Prevents the purchase of products that are marked as `INACTIVE`.
- **Minimum Value**: Ensures that the final amount to be paid by the customer is at least **R$ 10.00**.

### 3. 📋 Applied Business Rules

#### 🎫 Discount Coupon
- **Percentage**: Applies a percentage discount on the order subtotal.
- **Discount Cap**: Limits the discount amount to a predefined maximum cap (e.g., a maximum of R$ 50.00).
- **Expiration Date**: The coupon is only applied if the current date is before its expiration date.

#### 💰 Tax (ICMS)
- **Rate**: 18%.
- **Condition**: The tax is applied exclusively to the value of items in the `ELECTRONICS` category.

#### 🚚 Shipping
- **Free Shipping**: Granted for orders with a subtotal equal to or greater than **R$ 200.00**.
- **Standard Shipping**: For orders below R$ 200.00, the cost is **R$ 20.00**.
- **Shipping to Interior**: If the delivery region is `INTERIOR` and shipping is not free, the cost is **R$ 30.00**.

#### 🎁 Cashback
- **Percentage**: 1% of the subtotal value.
- **Condition**: Cashback is granted only if no discount coupon is applied to the order.

### 4. 🧪 Quality and Testing
All business logic implemented in the `CheckoutService` class is validated by a complete suite of unit tests using **JUnit 5**. The tests cover all scenarios, including:

- ✅ **Happy paths** (standard calculations).
- ⚠️ **Edge cases** (e.g., purchase value equal to the free shipping limit).
- ❌ **Error scenarios** (e.g., expired coupon, insufficient stock).