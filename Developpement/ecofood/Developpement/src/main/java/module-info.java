module tn.ecofood.ecofood {
    requires javafx.controls;
    requires javafx.fxml;

    opens tn.ecofood.ecofood to javafx.fxml;
    opens tn.ecofood.ecofood.ui to javafx.fxml;

    exports tn.ecofood.ecofood;
}
