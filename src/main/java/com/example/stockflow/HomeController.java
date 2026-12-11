package com.example.stockflow;
import javafx.fxml.FXML; import javafx.scene.control.Alert; import javafx.scene.control.Label; import javafx.scene.control.ContentDisplay; import javafx.scene.layout.HBox; import javafx.geometry.Pos; import java.time.LocalDate;
public class HomeController {
 @FXML private Label homeStats; @FXML private Label welcomeTitle;
 // shows product count and low stock alert
 @FXML public void initialize(){ if(homeStats!=null){
  String t=StockFlowApp.products.size()+" products registered";
  homeStats.setStyle("");
  homeStats.setGraphic(null);
  if(Settings.lowStockAlerts()){
   int limit=Settings.lowStockThreshold();
   // Same rule as the Order page. Urgent is half the limit or less
   long urgent=StockFlowApp.products.stream().filter(p->p.getStock()<=limit/2).count();
   long moderate=StockFlowApp.products.stream().filter(p->p.getStock()>limit/2&&p.getStock()<=limit).count();
   if(urgent+moderate>0){
    // One line: "! 1 urgent · 1 moderate !" (red urgent, yellow moderate)
    String red="#ef4444", yellow="#f59e0b";
    String worst=urgent>0?red:yellow;
    HBox row=new HBox(8);
    row.setAlignment(Pos.CENTER);
    row.getChildren().add(alertText("!",worst,24));
    if(urgent>0) row.getChildren().add(alertText(urgent+" urgent",red,16));
    if(urgent>0&&moderate>0) row.getChildren().add(alertText("\u00B7","#9fb3c8",16));
    if(moderate>0) row.getChildren().add(alertText(moderate+" moderate",yellow,16));
    row.getChildren().add(alertText("!",worst,24));
    homeStats.setContentDisplay(ContentDisplay.BOTTOM);
    homeStats.setGraphic(row);
   }
  }
  homeStats.setText(t);
 }
  // store name in the welcome title
  if(welcomeTitle!=null&&!Settings.storeName().isBlank()) welcomeTitle.setText("Welcome to "+Settings.storeName());
 }
 // small colored text for the alert row
 private static Label alertText(String text,String color,int size){
  Label l=new Label(text);
  l.setStyle("-fx-text-fill: "+color+"; -fx-font-size: "+size+"px; -fx-font-weight: bold;");
  return l;
 }
 // button handlers, each opens a page
 @FXML private void handleProfile(){StockFlowApp.navigate("profilepage.fxml","StockPos | Profile",495,765);}
 @FXML private void handleSettings(){StockFlowApp.navigate("settingspage.fxml","StockPos | Settings",495,765);}
 @FXML private void handleProducts(){StockFlowApp.navigate("productpage.fxml","StockPos | Products",495,765);}
 @FXML private void handleSales(){StockFlowApp.navigate("pospage.fxml","StockPos | Point of Sale",1000,700);}
 @FXML private void handleInventory(){StockFlowApp.navigate("inventorypage.fxml","StockPos | Inventory",495,765);}
 @FXML private void handleLowStock(){StockFlowApp.navigate("orderpage.fxml","StockPos | Low Stock",495,765);}
 @FXML private void handleRecentSales(){StockFlowApp.navigate("salespage.fxml","StockPos | Sales History",900,650);}
 @FXML private void handlePerformance(){StockFlowApp.navigate("performancepage.fxml","StockPos | Sales Performance",900,700);}
 @FXML private void handleHome() {StockFlowApp.navigate("homepage.fxml", "StockPos | Home", 495, 765);}

 // simple popup message
 static void message(String title,String msg){Alert a=new Alert(Alert.AlertType.INFORMATION);a.setTitle(title);a.setHeaderText(null);a.setContentText(msg);a.showAndWait();}
}