package com.example.stockflow;
import javafx.fxml.FXML; import javafx.collections.FXCollections; import javafx.scene.control.*; import javafx.scene.layout.VBox; import javafx.scene.layout.HBox; import javafx.geometry.Insets; import java.time.LocalDateTime;

public class PosController {
 // screen controls
 @FXML private TextField searchField; @FXML private VBox productContainer,cartContainer; @FXML private Label productCount,cartCount,totalLabel; @FXML private ComboBox<String> paymentMethod; @FXML private TextField amountReceived; @FXML private Label changeLabel;
 // setup, listeners refresh the screen
 @FXML public void initialize(){paymentMethod.setItems(FXCollections.observableArrayList("Cash","GCash"));paymentMethod.setValue(Settings.defaultPayment());renderProducts();renderCart();searchField.textProperty().addListener((o,a,b)->renderProducts());amountReceived.textProperty().addListener((o,a,b)->updateChange());paymentMethod.valueProperty().addListener((o,a,b)->updateChange());updateChange();}
 // enter on the search box adds an exact ID match
 @FXML private void handleSearch(){String code=searchField.getText().trim();if(code.isEmpty())return;Product exact=StockFlowApp.productIndex.get("I:"+code.toUpperCase());if(exact!=null){addToCart(exact);searchField.clear();}else renderProducts();}
 // list products that match the search
 private void renderProducts(){productContainer.getChildren().clear();String q=searchField==null?"":searchField.getText().trim().toLowerCase();int count=0;for(Product p:StockFlowApp.products){if(!q.isBlank()&&!p.getName().toLowerCase().contains(q)&&!p.getId().toLowerCase().contains(q))continue;count++;HBox row=new HBox(10);row.setPadding(new Insets(10));row.getStyleClass().add("product-card");VBox detail=new VBox(4);Label name=new Label(p.getName());name.getStyleClass().add("card-title");Label meta=new Label(p.getId()+" • "+p.getCategory()+" • Stock: "+p.getStock());meta.setStyle("-fx-text-fill: #718096; -fx-font-size: 11px;");Label price=new Label(StockFlowApp.money(p.getPrice()));price.setStyle("-fx-text-fill: #147d64; -fx-font-weight: bold;");detail.getChildren().addAll(name,meta,price);HBox.setHgrow(detail,javafx.scene.layout.Priority.ALWAYS);Button add=new Button(p.getStock()>0?"+ Add":"Out of stock");add.setDisable(p.getStock()<=0);add.setOnAction(e->addToCart(p));row.getChildren().addAll(detail,add);productContainer.getChildren().add(row);}productCount.setText(count+" product(s) found. Select an item to add it to the sale.");}
 // add to cart, cannot go over stock
 private void addToCart(Product p){if(p.getStock()<=0){HomeController.message("Out of stock",p.getName()+" is unavailable.");return;}for(CartItem c:StockFlowApp.cart)if(c.getProduct()==p){if(c.getQuantity()>=p.getStock()){HomeController.message("Stock limit","Cart quantity cannot exceed available stock.");return;}c.setQuantity(c.getQuantity()+1);StockFlowApp.undoStack.push(p);renderCart();return;}StockFlowApp.cart.add(new CartItem(p,1));StockFlowApp.undoStack.push(p);renderCart();}
 // redraws cart rows and total
 private void renderCart(){if(cartContainer==null)return;cartContainer.getChildren().clear();for(CartItem item:StockFlowApp.cart){HBox row=new HBox(6);row.setPadding(new Insets(8));row.getStyleClass().add("cart-row");VBox labels=new VBox(3);Label cartName=new Label(item.getProduct().getName());cartName.getStyleClass().add("card-title");labels.getChildren().addAll(cartName,new Label(StockFlowApp.money(item.getProduct().getPrice())+" × "+item.getQuantity()+" = "+StockFlowApp.money(item.getLineTotal())));HBox.setHgrow(labels,javafx.scene.layout.Priority.ALWAYS);Button minus=new Button("−");minus.setOnAction(e->{if(item.getQuantity()>1)item.setQuantity(item.getQuantity()-1);else StockFlowApp.cart.remove(item);renderCart();});Button plus=new Button("+");plus.setOnAction(e->{if(item.getQuantity()<item.getProduct().getStock())item.setQuantity(item.getQuantity()+1);else HomeController.message("Stock limit","Not enough stock available.");renderCart();});row.getChildren().addAll(labels,minus,plus);cartContainer.getChildren().add(row);}int units=StockFlowApp.cart.stream().mapToInt(CartItem::getQuantity).sum();cartCount.setText(units+" item(s)  |  "+StockFlowApp.heldSales.size()+" held");totalLabel.setText(StockFlowApp.money(cartTotal()));updateChange();}
 // empties the cart
 @FXML private void clearCart(){StockFlowApp.cart.clear();StockFlowApp.undoStack.clear();renderCart();}

 /** STACK: removes the newest unit from the cart (LIFO). */
 @FXML private void undoLast(){
  while(!StockFlowApp.undoStack.isEmpty()){
   Product p=StockFlowApp.undoStack.pop();
   for(CartItem c:StockFlowApp.cart)if(c.getProduct()==p){
    if(c.getQuantity()>1)c.setQuantity(c.getQuantity()-1);else StockFlowApp.cart.remove(c);
    renderCart();return;}
  }
  HomeController.message("Nothing to undo","No recently added item to remove.");}

 /** QUEUE: holds the current sale at the back (FIFO). */
 @FXML private void holdSale(){
  if(StockFlowApp.cart.isEmpty()){HomeController.message("Empty sale","Add items before holding a sale.");return;}
  java.util.List<CartItem> copy=new java.util.ArrayList<>();
  for(CartItem c:StockFlowApp.cart)copy.add(new CartItem(c.getProduct(),c.getQuantity()));
  StockFlowApp.heldSales.offer(copy);StockFlowApp.cart.clear();StockFlowApp.undoStack.clear();renderCart();
  HomeController.message("Sale held",StockFlowApp.heldSales.size()+" held sale(s) waiting.");}

 /** QUEUE: brings back the oldest held sale. */
 @FXML private void resumeSale(){
  if(!StockFlowApp.cart.isEmpty()){HomeController.message("Cart not empty","Complete, hold or clear the current sale first.");return;}
  java.util.List<CartItem> held=StockFlowApp.heldSales.poll();
  if(held==null){HomeController.message("No held sales","There are no pending transactions.");return;}
  for(CartItem c:held){int qty=Math.min(c.getQuantity(),c.getProduct().getStock());if(qty>0){StockFlowApp.cart.add(new CartItem(c.getProduct(),qty));for(int i=0;i<qty;i++)StockFlowApp.undoStack.push(c.getProduct());}}
  renderCart();}
 // finish the sale, stock goes back if saving fails
 @FXML private void checkout(){if(StockFlowApp.cart.isEmpty()){HomeController.message("Empty sale","Add at least one product before completing the sale.");return;}for(CartItem c:StockFlowApp.cart)if(c.getQuantity()>c.getProduct().getStock()){HomeController.message("Stock changed","One or more products no longer have enough stock.");return;}if(!cashOk())return;double total=cartTotal();String summary=StockFlowApp.cart.stream().map(c->c.getProduct().getName()+" x"+c.getQuantity()).reduce((a,b)->a+", "+b).orElse("");String id="S"+System.currentTimeMillis();Sale sale=new Sale(id,LocalDateTime.now(),total,paymentMethod.getValue(),summary);try{for(CartItem c:StockFlowApp.cart)c.getProduct().setStock(c.getProduct().getStock()-c.getQuantity());DataStore.saveProducts(StockFlowApp.products);DataStore.appendSale(sale);StockFlowApp.sales.add(sale);String extra=receiptExtra(total);amountReceived.clear();StockFlowApp.cart.clear();StockFlowApp.undoStack.clear();renderProducts();renderCart();Alert a=new Alert(Alert.AlertType.INFORMATION,"Sale completed successfully.\nReceipt: "+id+"\nTotal: "+StockFlowApp.money(total)+extra,ButtonType.OK);a.setHeaderText("Payment recorded");a.showAndWait();}catch(Exception ex){for(CartItem c:StockFlowApp.cart)c.getProduct().setStock(c.getProduct().getStock()+c.getQuantity());try{DataStore.saveProducts(StockFlowApp.products);}catch(Exception ignored){}renderProducts();HomeController.message("Save failed","Could not save this sale: "+ex.getMessage());}}
 // sum of all cart lines
 private double cartTotal(){return StockFlowApp.cart.stream().mapToDouble(CartItem::getLineTotal).sum();}
 private boolean isCash(){return "Cash".equals(paymentMethod.getValue());}
 // shows change or short amount
 private void updateChange(){
  if(amountReceived==null||changeLabel==null||paymentMethod==null)return;
  amountReceived.setDisable(!isCash()); if(!isCash()){changeLabel.setText("—");return;}
  String txt=amountReceived.getText()==null?"":amountReceived.getText().trim();
  if(txt.isEmpty()){changeLabel.setText(StockFlowApp.money(0));return;}
  // cents avoid decimal errors
  try{long diff=Math.round(Double.parseDouble(txt)*100)-Math.round(cartTotal()*100);changeLabel.setText(diff<0?"Short "+StockFlowApp.money(-diff/100.0):StockFlowApp.money(diff/100.0));}
  catch(NumberFormatException e){changeLabel.setText("Invalid amount");}}
 // blocks the sale if cash is not enough
 private boolean cashOk(){
  if(!isCash())return true; String txt=amountReceived.getText()==null?"":amountReceived.getText().trim(); if(txt.isEmpty())return true;
  try{if(Math.round(Double.parseDouble(txt)*100)<Math.round(cartTotal()*100)){HomeController.message("Not enough cash","The amount received is less than the total.");return false;}return true;}
  catch(NumberFormatException e){HomeController.message("Invalid amount","Enter the cash received as a number.");return false;}}
 // extra receipt lines for cash
 private String receiptExtra(double total){
  if(!isCash())return ""; String txt=amountReceived.getText()==null?"":amountReceived.getText().trim(); if(txt.isEmpty())return "";
  try{double got=Double.parseDouble(txt);return "\nReceived: "+StockFlowApp.money(got)+"\nChange: "+StockFlowApp.money(Math.round(got*100)/100.0-Math.round(total*100)/100.0);}catch(NumberFormatException e){return "";}}
 @FXML private void handleHome(){StockFlowApp.navigate("homepage.fxml","StockPos | Home",495,765);}
}