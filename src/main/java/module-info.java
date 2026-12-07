module edu.uni.clinicacitas {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.microsoft.sqlserver.jdbc;

    opens edu.uni.clinicacitas to javafx.fxml;
    opens edu.uni.clinicacitas.controller to javafx.fxml;
    exports edu.uni.clinicacitas;
}