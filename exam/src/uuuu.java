class Order {
    public double weight;
    public double distance;
    public double amount;
    public String region;
    public boolean express;
    public boolean loyaltyMember;
    public boolean holiday;

    public Order(double weight, double distance, double amount, String region, boolean express, boolean loyaltyMember, boolean holiday) {
        this.weight = weight;
        this.distance = distance;
        this.amount = amount;
        this.region = region;
        this.express = express;
        this.loyaltyMember = loyaltyMember;
        this.holiday = holiday;
    }
}

interface IDeliveryDirection {
    double calculateDeliveryCost(Order order);
    String getName();
}

class StandardDeliveryDirection implements IDeliveryDirection {
    @Override
    public double calculateDeliveryCost(Order order) {
        return 50 + order.weight * 10 + order.distance * 2;
    }

    @Override
    public String getName() {
        return "StandardDeliveryDirection";
    }
}

class ExpressDeliveryDirection implements IDeliveryDirection {
    @Override
    public double calculateDeliveryCost(Order order) {
        return 80 + order.weight * 12 + order.distance * 3;
    }

    @Override
    public String getName() {
        return "ExpressDeliveryDirection";
    }
}

class FreeDeliveryDirection implements IDeliveryDirection {
    private IDeliveryDirection base;
    private double threshold;

    public FreeDeliveryDirection(IDeliveryDirection base, double threshold) {
        this.base = base;
        this.threshold = threshold;
    }

    @Override
    public double calculateDeliveryCost(Order order) {
        if (order.amount >= threshold) {
            return 0;
        }
        return base.calculateDeliveryCost(order);
    }

    @Override
    public String getName() {
        return "FreeDeliveryDirection";
    }
}

class RegionalDeliveryDirection implements IDeliveryDirection {
    private IDeliveryDirection base;

    public RegionalDeliveryDirection(IDeliveryDirection base) {
        this.base = base;
    }

    @Override
    public double calculateDeliveryCost(Order order) {
        double cost = base.calculateDeliveryCost(order);
        if ("remote".equalsIgnoreCase(order.region)) {
            cost += 200;
        } else if ("suburban".equalsIgnoreCase(order.region)) {
            cost += 80;
        } else {
            cost += 20;
        }
        return cost;
    }

    @Override
    public String getName() {
        return "RegionalDeliveryDirection(" + base.getName() + ")";
    }
}

class DiscountDeliveryDirection implements IDeliveryDirection {
    private IDeliveryDirection base;
    private double discountPercent;

    public DiscountDeliveryDirection(IDeliveryDirection base, double discountPercent) {
        this.base = base;
        this.discountPercent = discountPercent;
    }

    @Override
    public double calculateDeliveryCost(Order order) {
        double cost = base.calculateDeliveryCost(order);
        return cost - cost * discountPercent / 100.0;
    }

    @Override
    public String getName() {
        return "DiscountDeliveryDirection(" + base.getName() + ")";
    }
}

class LoyaltyProgramDeliveryDirection implements IDeliveryDirection {
    private IDeliveryDirection base;

    public LoyaltyProgramDeliveryDirection(IDeliveryDirection base) {
        this.base = base;
    }

    @Override
    public double calculateDeliveryCost(Order order) {
        double cost = base.calculateDeliveryCost(order);
        return cost * 0.90;
    }

    @Override
    public String getName() {
        return "LoyaltyProgramDeliveryDirection(" + base.getName() + ")";
    }
}

class HolidayDeliveryDirection implements IDeliveryDirection {
    private IDeliveryDirection base;

    public HolidayDeliveryDirection(IDeliveryDirection base) {
        this.base = base;
    }

    @Override
    public double calculateDeliveryCost(Order order) {
        double cost = base.calculateDeliveryCost(order);
        return cost * 0.85;
    }

    @Override
    public String getName() {
        return "HolidayDeliveryDirection(" + base.getName() + ")";
    }
}

class DeliveryContext {
    private IDeliveryDirection direction;

    public void setDirection(IDeliveryDirection direction) {
        this.direction = direction;
    }

    public double calculate(Order order) {
        if (direction == null) {
            throw new IllegalStateException("Delivery direction not set");
        }
        double cost = direction.calculateDeliveryCost(order);
        Logger.log("Выбрана стратегия: " + direction.getName());
        Logger.log("Параметры заказа: вес=" + order.weight + ", расстояние=" + order.distance + ", сумма=" + order.amount + ", регион=" + order.region + ", экспресс=" + order.express + ", лояльность=" + order.loyaltyMember + ", праздник=" + order.holiday);
        Logger.log("Итоговая стоимость доставки: " + cost);
        return cost;
    }
}

class Logger {
    public static void log(String message) {
        System.out.println("[LOG] " + message);
    }
}

public class uuuu {
    public static void main(String[] args) {
        DeliveryContext context = new DeliveryContext();

        Order standardOrder = new Order(2.5, 150, 800, "city", false, false, false);
        Order expressOrder = new Order(1.2, 80, 400, "city", true, false, false);
        Order freeOrder = new Order(3.0, 100, 1500, "suburban", false, false, false);
        Order loyaltyHolidayOrder = new Order(4.0, 250, 900, "remote", false, true, true);

        calculateDelivery(context, standardOrder);
        calculateDelivery(context, expressOrder);
        calculateDelivery(context, freeOrder);
        calculateDelivery(context, loyaltyHolidayOrder);
    }

    private static void calculateDelivery(DeliveryContext context, Order order) {
        IDeliveryDirection baseDirection;
        if (order.amount >= 1000) {
            baseDirection = new FreeDeliveryDirection(new StandardDeliveryDirection(), 1000);
        } else if (order.express) {
            baseDirection = new ExpressDeliveryDirection();
        } else {
            baseDirection = new StandardDeliveryDirection();
        }

        IDeliveryDirection regional = new RegionalDeliveryDirection(baseDirection);

        IDeliveryDirection result = regional;
        if (order.loyaltyMember) {
            result = new LoyaltyProgramDeliveryDirection(result);
        }
        if (order.holiday) {
            result = new HolidayDeliveryDirection(result);
        }
        if (order.amount >= 500 && order.amount < 1000) {
            result = new DiscountDeliveryDirection(result, 10);
        }

        context.setDirection(result);
        System.out.println("=== Рассчет доставки для заказа ===");
        context.calculate(order);
        System.out.println();
    }
}