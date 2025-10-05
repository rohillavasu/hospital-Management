package HospitalManagmentSystem;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class HospitalManagmentSystem {
    private static final String url = "jdbc:mysql://localhost:3306/hospital";
    private static final String username = "root";
    private static final String password = "vasupri";

    public static void main(String[] args) {
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
        }
        catch(Exception e){
            e.printStackTrace();
        }
        Scanner scanner = new Scanner(System.in);
        try {
            Connection connection  = DriverManager.getConnection(url,username,password);
            Patient patient = new Patient(connection,scanner);
            Doctor doctor = new Doctor(connection);
            while(true){
                System.out.println("HOSPITAL MANAGEMENT SYSTEM ");
                System.out.println("1. add patient");
                System.out.println("2. view Patient");
                System.out.println("3. view Doctor");
                System.out.println("4. book Appointment");
                System.out.println("5. Exit");
                System.out.println("Enter Your Choice");
                int choice = scanner.nextInt();

                switch(choice){
                    case 1:
                        // add patient
                        patient.addPatient();
                    case 2:
                        patient.viewPatient();
                        // view patient
                    case 3:
                        // view doctor
                        doctor.viewDoctors();
                    case 4:
                        // book appointment
                        bookAppointment(patient,doctor,connection,scanner);
                    case 5:
                        // exit
                    default:
                        System.out.println("Invalid choice ");
                }

            }
        }
        catch (Exception e){
            e.printStackTrace();
        }
    }
    public static void bookAppointment(Patient patient, Doctor doctor,Connection connection,Scanner scanner){
        System.out.println("Enter patient id");
        int patientId = scanner.nextInt();
        System.out.println("Enter Doctor Id");
        int doctorId = scanner.nextInt();
        System.out.println("Enter the appointment date DD-MM-YYYY");
        String appointmentDate = scanner.next();
        if(patient.getPatientById(patientId) && doctor.getDoctorById(doctorId)){
            if(checkDoctorAvailability(doctorId,appointmentDate,connection)){
                String appointmentQuery = "INSERT INTO appointments(patient_id, doctor_id, appointment_date) VALUES(?, ?, ?)";
                try {
                    PreparedStatement preparedStatement = connection.prepareStatement(appointmentQuery);
                    preparedStatement.setInt(1, patientId);
                    preparedStatement.setInt(2,doctorId);
                    preparedStatement.setString(3,appointmentDate);
                    int rowAffected = preparedStatement.executeUpdate();
                    if(rowAffected>0){
                        System.out.println("appointment Booked");
                    }
                    else{
                        System.out.println("failed to booked a appointment");
                    }
                }catch(Exception e){
                    e.printStackTrace();
                    
                }
            }
            else{
                System.out.println("Doctor is not available in this Date");
            }

        }else{
            System.out.println("Either doctor or Patient doesn't Exists");
        }
    }
    public static boolean checkDoctorAvailability(int doctorId, String appointmentDate,Connection connection){
           String query = "SELECT COUNT(*) FROM appointments WHERE doctor_id = ? AND appointment_date = ?";
           try {
               PreparedStatement preparedStatement = connection.prepareStatement(query);
               preparedStatement.setInt(1,doctorId);
               preparedStatement.setString(2,appointmentDate);
               ResultSet resultSet = preparedStatement.executeQuery();
               if(resultSet.next()){
                   int count = resultSet.getInt(1);
                   if(count == 0){
                       return true;
                   }
                   else{
                       return false;
                   }
               }
           }
           catch (Exception e){
               e.printStackTrace();
           }
           return false;
    }
}
