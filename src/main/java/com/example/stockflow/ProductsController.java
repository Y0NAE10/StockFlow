package com.example.stockflow;
import javafx.event.ActionEvent;
import javafx.fxml.FXML; import javafx.scene.control.*; import javafx.scene.layout.VBox; import javafx.geometry.Insets; import javafx.scene.layout.HBox;

public class ProductsController {
 // page controls
 @FXML private TextField searchField; @FXML private VBox productContainer; @FXML private ComboBox<String> sortBox;
 // setup sort box and search
 @FXML public void initialize(){
  if(sortBox!=null){sortBox.setItems(javafx.collections.FXCollections.observableArrayList("Sort: ID","Sort: Name (A-Z)","Sort: Price (low-high)","Sort: Stock (low-high)"));sortBox.setValue("Sort: ID");sortBox.valueProperty().addListener((o,a,b)->render());}
  render(); if(searchField!=null) searchField.textProperty().addListener((o,a,b)->render());}
 // Category drop-down: pick one or type a new one
 private ComboBox<String> categoryBox(String selected){
  ComboBox<String> box=new ComboBox<>(javafx.collections.FXCollections.observableArrayList(CategoryStore.all()));
  box.setEditable(true);
  box.setMaxWidth(Double.MAX_VALUE);
  box.setPromptText("Choose or type a category");
  box.setValue(selected);
  return box;
 }
 // typed text, or General if empty
 private String categoryOf(ComboBox<String> box){
  String typed=box.getEditor().getText()==null?"":box.getEditor().getText().trim();
  return typed.isEmpty()?"General":CategoryStore.add(typed);
 }
 @FXML private void handleSearch(){render();}
 // dialog to add a product
 @FXML private void handleAddProduct(){Dialog<ButtonType>d=new Dialog<>();d.setTitle("Add product");d.setHeaderText("Enter product details");ButtonType save=new ButtonType("Save",ButtonBar.ButtonData.OK_DONE);d.getDialogPane().getButtonTypes().addAll(save,ButtonType.CANCEL);TextField n=new TextField();n.setPromptText("Product name");ComboBox<String> c=categoryBox("General");TextField p=new TextField();p.setPromptText("Price (PHP)");TextField q=new TextField();q.setPromptText("Stock quantity");VBox form=new VBox(8,new Label("Name"),n,new Label("Category"),c,new Label("Price"),p,new Label("Stock"),q);form.setPadding(new Insets(10));d.getDialogPane().setContent(form);d.setResultConverter(x->x==save?save:null);if(d.showAndWait().orElse(ButtonType.CANCEL)!=save)return;try{if(n.getText().isBlank())throw new IllegalArgumentException("Product name is required.");double price=Double.parseDouble(p.getText());int stock=Integer.parseInt(q.getText());if(price<0||stock<0)throw new IllegalArgumentException("Price and stock must not be negative.");StockFlowApp.products.add(new Product(StockFlowApp.nextProductId(),n.getText().trim(),categoryOf(c),price,stock));StockFlowApp.rebuildIndex();StockFlowApp.saveProducts();render();}catch(Exception ex){HomeController.message("Cannot add product",ex instanceof NumberFormatException?"Enter a valid price and whole-number stock quantity.":ex.getMessage());}}
 @FXML private void handleProfile(){StockFlowApp.navigate("profilepage.fxml","StockPos | Profile",495,765);}
 @FXML private void handleHome(){StockFlowApp.navigate("homepage.fxml","StockPos | Home",495,765);}
 @FXML private void handleSettings(){StockFlowApp.navigate("settingspage.fxml","StockPos | Settings",495,765);}
 // sort choice from the box
 private java.util.Comparator<Product> sortOrder(){
  String s=sortBox==null?"":String.valueOf(sortBox.getValue());
  if(s.contains("Name"))return Algorithms.BY_NAME; if(s.contains("Price"))return Algorithms.BY_PRICE; if(s.contains("Stock"))return Algorithms.BY_STOCK; return Algorithms.BY_ID;}
 // filter, sort, then show
 private void render(){
  if(productContainer==null)return; productContainer.getChildren().clear();
  String q=searchField==null?"":searchField.getText().trim().toLowerCase();
  java.util.List<Product> shown=new java.util.ArrayList<>();
  // fuzzy name match or ID match
  for(Product p:StockFlowApp.products){ if(q.isBlank()||Algorithms.fuzzyContains(p.getName(),q)||p.getId().toLowerCase().contains(q)) shown.add(p); }
  // sort the shown list
  java.util.List<Product> ordered=Algorithms.sort(shown,sortOrder());
  // Exact-name lookup (binary search, list sorted by name)
  if(!q.isBlank()){java.util.List<Product> byName=Algorithms.sort(shown,Algorithms.BY_NAME);int hit=Algorithms.binarySearchByName(byName,q);if(hit>=0){Product exact=byName.get(hit);ordered=new java.util.ArrayList<>(ordered);ordered.remove(exact);ordered.add(0,exact);}}
  for(Product p:ordered) productContainer.getChildren().add(card(p));
  if(shown.isEmpty()){Label none=new Label("No products found.");none.getStyleClass().add("muted");productContainer.getChildren().add(none);}}
 // card for one product
 private VBox card(Product p){
  VBox card=new VBox(6); card.getStyleClass().add("product-card");
  Label name=new Label(p.getName()); name.getStyleClass().add("card-title");
  int st=p.getStock();
  // 2 or less is urgent, 5 or less is low
  Label badge=new Label(st<=0?"Out of stock":st<=2?"Urgent: "+st+" left":st<=5?"Low: "+st+" left":"In stock: "+st);
  badge.getStyleClass().addAll("badge",st<=2?"badge-urgent":st<=5?"badge-low":"badge-ok");
  javafx.scene.layout.Region gap=new javafx.scene.layout.Region(); HBox.setHgrow(gap,javafx.scene.layout.Priority.ALWAYS);
  HBox top=new HBox(8,name,gap,badge); top.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
  Label detail=new Label(p.getId()+" • "+p.getCategory()); detail.getStyleClass().add("muted");
  Label price=new Label(StockFlowApp.money(p.getPrice())); price.getStyleClass().add("price-label");
  Button edit=new Button("Edit"); edit.getStyleClass().add("secondary-button"); edit.setOnAction(e->edit(p));
  Button del=new Button("Delete"); del.getStyleClass().add("danger-button"); del.setOnAction(e->delete(p));
  card.getChildren().addAll(top,detail,price,new HBox(8,edit,del)); return card;}
 // edit dialog
 private void edit(Product p){
  Dialog<ButtonType> d=new Dialog<>(); d.setTitle("Edit product"); d.setHeaderText("Edit "+p.getName());
  ButtonType save=new ButtonType("Save",ButtonBar.ButtonData.OK_DONE); d.getDialogPane().getButtonTypes().addAll(save,ButtonType.CANCEL);
  TextField n=new TextField(p.getName()),pr=new TextField(String.valueOf(p.getPrice())),st=new TextField(String.valueOf(p.getStock())); ComboBox<String> c=categoryBox(p.getCategory());
  VBox form=new VBox(8,new Label("Name"),n,new Label("Category"),c,new Label("Price"),pr,new Label("Stock"),st); form.setPadding(new Insets(10)); d.getDialogPane().setContent(form);
  if(d.showAndWait().orElse(ButtonType.CANCEL)!=save)return;
  try{
   if(n.getText().isBlank())throw new IllegalArgumentException("Product name is required.");
   double price=Double.parseDouble(pr.getText().trim()); int stock=Integer.parseInt(st.getText().trim());
   if(price<=0||stock<0)throw new IllegalArgumentException("Price must be above 0 and stock cannot be negative.");
   p.setName(n.getText().trim()); p.setCategory(categoryOf(c)); p.setPrice(price); p.setStock(stock);
   StockFlowApp.rebuildIndex(); StockFlowApp.saveProducts(); render();
  }catch(Exception ex){HomeController.message("Cannot save changes",ex instanceof NumberFormatException?"Enter a valid price and whole-number stock quantity.":ex.getMessage());}}
 // confirm then delete
 private void delete(Product p){
  Alert a=new Alert(Alert.AlertType.CONFIRMATION,"Delete "+p.getName()+"? This cannot be undone.",ButtonType.OK,ButtonType.CANCEL); a.setHeaderText("Delete product");
  if(a.showAndWait().orElse(ButtonType.CANCEL)!=ButtonType.OK)return;
  // also remove it from the cart
  StockFlowApp.cart.removeIf(ci->ci.getProduct()==p); StockFlowApp.products.remove(p); StockFlowApp.rebuildIndex(); StockFlowApp.saveProducts(); render();}
}