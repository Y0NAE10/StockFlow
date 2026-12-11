StockFlow

Point-of-Sale and Inventory Management System for Sari-Sari stores. StockFlow is a Java-based desktop application developed to help small sari-sari stores manage product records, process sales transactions, monitor inventory, and review sales performance.

This is a school prototype; it does not connect to a real payment gateway or bank

== Java Version and Technologies ==

- Java Development Kit (JDK) 21
- JavaFX 21.0.6
- Maven 3.9 or later
- FXML
- CSS

== Software Requirements ==

Before running the application, make sure you have:

- JDK 21
- Maven 3.9+ (IntelliJ IDEA can import the `pom.xml` and manage Maven)

== Setup Procedure ==

1. Download or clone the project repository.
2. Extract the project files if downloaded as a ZIP.
3. Open IntelliJ IDEA.
4. Open the project folder containing the pom.xml file.
5. Set the Project SDK to JDK 21.
6. Wait for Maven to download the required dependencies.

== Run Instructions ==

1. Open this folder in IntelliJ IDEA as a Maven project.
2. Set Project SDK to JDK 21.
3. Wait for Maven dependencies to download.
4. Run `mvn javafx:run` from the folder containing `pom.xml`.

== Sample Data ==

The project includes sample product, sales, resource, settings, and user data stored in the data/ folder.

Sample account: 
 - Username: y0nae
 - Password: 1234

Product and sales information are stored in local TSV files. Account-specific data is stored in separate folders under data/accounts/.

== Completed Functions ==

Account Management

- User sign-up and sign-in.

- Local account storage.

- Change password and log out.

Product Management

- Add, view, edit, and delete products.

- Search products by name or ID.

- Typo-tolerant product search.

- Sort product records.

Point-of-Sale

- Search and add products to the cart.

- Adjust product quantities.

- Undo the most recently added cart item.

- Hold and resume sales.

- Select Cash or GCash as the payment method.

- Calculate the total and change.

- Complete sales and automatically deduct product stock.

Inventory Management

- View low-stock products.

- Sort products according to stock levels.

- Set the low-stock threshold.

Store Resource Management

- Add, view, edit, and delete store resources.

- Search resource records.

- Record resource quantities, units, and reorder levels.

Sales and Performance

- View completed sales transactions.

- Calculate today's sales and the current month's sales.

- Display total transactions and average sale.

- Show best-selling products.

- Refresh and export the performance report as a text file.

Settings

- Choose between English and Filipino.

- Change the application theme.

- Configure low-stock alerts and threshold.

- Set the default payment method.

Data Structures and Algorithms

	- ArrayList: Stores product, sales, cart, and resource records

	- HashMap: Product lookup and sales unit counting

	- LinkedHashMap: Stores account records

	- Stack (ArrayDeque): Undoes the most recently added cart item

	- Queue (LinkedList): Holds sales transactions in order

	- Insertion Sort: Sorts lists with 20 items or fewer

	- Quick Sort: Sorts lists with more than 20 items

	- Binary Search: Searches for an exact product ID or name in a sorted list

	- Linear Search: Checks and searches through list items

	- Levenshtein Distance: Supports typo-tolerant product searching

	- Aggregation: Calculates sales totals and units sold

== Group Information ==

Institution: University of Negros Occidental - Recoletos
College: College of Information Technology
Course: BSIT 2nd year

Group Members:

- Baliwag, Gian Paolo G.
- Corot, Jamira D.
- Eufemio, Andre Jed D.



