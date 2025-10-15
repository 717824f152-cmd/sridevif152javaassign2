package assign2;

//AttendanceRecord.java
import java.time.LocalDate;

public class AttendanceRecord {
 private final String attendanceId;
 private final String memberId;
 private final LocalDate date;

 public AttendanceRecord(String attendanceId, String memberId, LocalDate date) {
     this.attendanceId = attendanceId;
     this.memberId = memberId;
     this.date = date;
 }

 public String getAttendanceId() { return attendanceId; }
 public String getMemberId() { return memberId; }
 public LocalDate getDate() { return date; }

 @Override
 public String toString() {
     return String.format("Attendance[%s] Member:%s Date:%s", attendanceId, memberId, date);
 }
}

