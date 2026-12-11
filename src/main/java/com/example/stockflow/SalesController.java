package com.example.stockflow;
import javafx.fxml.FXML;import javafx.collections.FXCollections;import javafx.scene.control.*;
import javafx.beans.property.SimpleStringProperty;import javafx.scene.control.TableColumn;
public class SalesController {
 // table and total label
 @FXML private Label totalLabel; @FXML private TableView<Sale> salesTable;
 // build columns and fill the table, newest first
 @FXML public void initialize(){TableColumn<Sale,String> id=new TableColumn<>("Receipt ID");id.setCellValueFactory(c->new SimpleStringProperty(c.getValue().getId()));TableColumn<Sale,String> date=new TableColumn<>("Date / Time");date.setCellValueFactory(c->new SimpleStringProperty(c.getValue().getFormattedDate()));TableColumn<Sale,String> items=new TableColumn<>("Items");items.setCellValueFactory(c->new SimpleStringProperty(c.getValue().getItemsSummary()));TableColumn<Sale,String> pay=new TableColumn<>("Payment");pay.setCellValueFactory(c->new SimpleStringProperty(c.getValue().getPaymentMethod()));TableColumn<Sale,String> total=new TableColumn<>("Total");total.setCellValueFactory(c->new SimpleStringProperty(StockFlowApp.money(c.getValue().getTotal())));salesTable.getColumns().setAll(id,date,items,pay,total);salesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);java.util.ArrayList<Sale> reverse=new java.util.ArrayList<>(StockFlowApp.sales);java.util.Collections.reverse(reverse);salesTable.setItems(FXCollections.observableArrayList(reverse));double sum=StockFlowApp.sales.stream().mapToDouble(Sale::getTotal).sum();totalLabel.setText("Total recorded sales: "+StockFlowApp.money(sum)+"    |    Transactions: "+StockFlowApp.sales.size());}
 // back to home
 @FXML private void handleHome(){StockFlowApp.navigate("homepage.fxml","StockPos | Home",495,765);}
}