module Wk11_Lab_Riasat {
	requires javafx.controls;
    requires javafx.graphics;
    requires javafx.base;
    requires java.sql;

    opens application to javafx.graphics, javafx.fxml, javafx.base;
    opens com.rn.week12.model to javafx.base;
}
