module Final_Fall2026_RiasatN {
    requires javafx.controls;
    requires javafx.graphics;
    requires javafx.base;
    requires java.sql;

    opens application to javafx.graphics, javafx.fxml, javafx.base;
    opens com.rn.finalexam.model to javafx.base;
}