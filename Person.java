package assign2;

//Person.java
public abstract class Person {
 private final int id;
 private String name;
 private int age;
 private String phone;

 public Person(int id, String name, int age, String phone) {
     this.id = id;
     setName(name);
     setAge(age);
     setPhone(phone);
 }

 public int getId() { return id; }
 public String getName() { return name; }
 public void setName(String name) {
     if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name required.");
     this.name = name.trim();
 }
 public int getAge() { return age; }
 public void setAge(int age) {
     if (age <= 0) throw new IllegalArgumentException("Age must be positive.");
     this.age = age;
 }
 public String getPhone() { return phone; }
 public void setPhone(String phone) {
     if (phone == null || phone.trim().isEmpty()) throw new IllegalArgumentException("Phone required.");
     this.phone = phone.trim();
 }

 @Override
 public String toString() {
     return String.format("ID:%d Name:%s Age:%d Phone:%s", id, name, age, phone);
 }
}
