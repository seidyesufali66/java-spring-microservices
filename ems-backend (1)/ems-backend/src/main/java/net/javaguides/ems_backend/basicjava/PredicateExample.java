package net.javaguides.ems_backend.basicjava;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class PredicateExample {
    public static void main(String[] args) {

//        record Order(String id, double total, boolean paid) {
//
//
//        }
//        List<Order> orders1 = Arrays.asList(
//                new Order("ORD-1", 120.0, true),
//                new Order("ORD-2", 45.0, true),
//                new Order("ORD-3", 250.0, false)
//        );
//
//        List<Order> orders = List.of(
//                new Order("ORD-1", 120.0, true),
//                new Order("ORD-2", 45.0, true),
//                new Order("ORD-3", 250.0, false)
//        );
//
//        Predicate<Order> isHighValue = order -> order.total() >= 100.0;
//        Predicate<Order> isPaid = Order::paid; // order -> order.paid();
//
//        List<Order> priorityOrders = orders.stream()
//                .filter(isHighValue.and(isPaid))
//                .toList();
//
//        System.out.println(priorityOrders); // [Order[id=ORD-1, total=120.0, paid=true]]
//        Records were introduced in Java 16.
//        Records are intended primarily for data carriers.
//        Record components are implicitly private and final.
//        Records are implicitly final classes, so you cannot extend a record.
//        You can implement interfaces with records.
//        You can add methods, validation, and custom constructors.
//        Records are shallowly immutable, not deeply immutable.
//        record Product(String name, String category, double price, int stock) {}
//        List<Product> catalog = List.of(
//                new Product("Laptop", "Electronics", 1200.0, 10),
//                new Product("Smartphone", "Electronics", 800.0, 5),
//                new Product("Headphones", "Electronics", 150.0, 20),
//                new Product("T-shirt", "Clothing", 25.0, 50),
//                new Product("Jeans", "Clothing", 60.0, 30)
//        );
//        List<String> affordableInStock = catalog.stream()
//                .filter(p -> p.stock() > 0 && p.price() >= 100.0)
//                .sorted(Comparator.comparingDouble(Product::price).thenComparing(Product::name).thenComparing(Product::category))
//                .map(p -> p.name() + " ($" + p.price() + ")")
//                .toList();
//
//        System.out.println(affordableInStock);
        record Employee(int id, String name, String department, int salary){}
        List<Employee> employees = List.of(
                new Employee(1, "Adam", "IT", 75000),
                new Employee(2, "Alex", "HR", 55000),
                new Employee(3, "John", "IT", 90000),
                new Employee(4, "Alice", "Finance", 65000),
                new Employee(5, "David", "HR", 45000),
                new Employee(6, "Andrew", "IT", 85000),
                new Employee(7, "Sara", "Finance", 70000),
                new Employee(8, "Abel", "IT", 60000),
                new Employee(9, "Mary", "HR", 80000),
                new Employee(10, "Daniel", "Finance", 50000)
        );
      List<Employee> emp1 =employees.stream()
              .filter(e->e.salary()>60000)
              .toList();
        List<String> emp2 =employees.stream()
                .map(e ->e.name().toUpperCase())
                .toList();
   emp2.forEach(System.out::println);
        Employee emp3 =employees.stream()
                .max(Comparator.comparingInt(Employee::salary)).orElse(null);
        double emp4 =employees.stream()
                        .mapToInt(Employee::salary).average().orElse(0);
        System.out.println(emp4);
        int emp5 = employees.stream()
                .mapToInt(Employee::salary).sum();
        System.out.println("The Average salary"+emp4);
        System.out.println("sum of the salaries"+emp5);
     System.out.println(emp3);
     List<String> emp6 =employees.stream()
             .filter(e->e.department().equals("IT"))
             .map(e->e.name())
             .toList();
     //Group employees by department
        Map<String, List<Employee>> emp8 = employees.stream()
                .collect(Collectors.groupingBy(Employee::department));
            emp8.forEach((department, empList) -> {
                System.out.println(department + "   " + empList);

            });
        Map<String, Employee> emp89=employees.stream()
                .collect(Collectors.groupingBy(Employee::department,
                        Collectors.collectingAndThen(Collectors.
                                maxBy(Comparator.comparingInt(Employee::salary)),
                                emp->emp.orElse(null))));
         emp89.forEach((department,    empList) -> {
             System.out.println(department + "   " + empList);

         });
        double emp10 =employees.stream()
                .map(Employee::salary).distinct()
                .sorted(Comparator.comparingInt(Integer::intValue).reversed()).skip(1).findFirst().orElse(0);
System.out.println("The second highest salary is: " + emp10);
    }

}