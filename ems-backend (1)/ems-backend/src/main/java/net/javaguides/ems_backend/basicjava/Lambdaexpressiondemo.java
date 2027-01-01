package net.javaguides.ems_backend.basicjava;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static org.hibernate.internal.util.collections.ArrayHelper.forEach;

public class Lambdaexpressiondemo {
    public static void main(String[] args) {
//
        List<Integer> list = Arrays.asList(1,2,3,4,5,6,7,8,9,10);
       List<Integer> evenNumber = list.stream().filter(n->n%2==0).toList();
       List<Integer> oddNumber = list.stream().filter(n->n%2==1).toList();
       for(Integer i:evenNumber){
           System.out.println(i);
       }
       List<Employee> lisofemployee=Arrays.asList(
               new Employee(2,"seid",20000),
                new Employee(3,"ahmed",30000),
               new Employee(3,"abebu",30000)
       );
       List<Employee> lisofemployee1= lisofemployee.stream().
               filter(e->e.getSalary()>25000)
               .filter(e->e.getName().startsWith("a"))
               .filter(e->e.getId()>2)
               .toList();
       lisofemployee1.forEach(e-> {
           System.out.println(e.getName());
           System.out.println(e.getSalary());
           System.out.println(e.getId());
       });
       }

       }






class Employee{
    int id;
    String name;
    int salary;

    public Employee(int id, String name, int salary) {
        this.id = id;
        this.name = name;
        this.salary = salary;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getSalary() {
        return salary;
    }
}
interface  Lambda{
    public Integer  squared(Integer n);
}
interface Lambda2{
    public  int add(int a,int b);
}