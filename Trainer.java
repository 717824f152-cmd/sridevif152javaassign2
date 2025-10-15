package assign2;


//Trainer.java
public class Trainer extends Person {
 private final String trainerId;
 private String specialty;

 public Trainer(int id, String trainerId, String name, int age, String phone, String specialty) {
     super(id, name, age, phone);
     this.trainerId = trainerId;
     this.specialty = (specialty == null) ? "" : specialty;
 }

 public String getTrainerId() { return trainerId; }
 public String getSpecialty() { return specialty; }
 public void setSpecialty(String specialty) { this.specialty = specialty; }

 @Override
 public String toString() {
     return String.format("Trainer[%s] %s Specialty:%s", trainerId, super.toString(), specialty);
 }
}
