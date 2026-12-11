package com.example.stockflow;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * English -> Filipino text table. Screens are written in English and Filipino is looked up here.
 * Lookup order: 1) exact text, 2) whole-text patterns, 3) fragments inside longer text.
 * To fix or add a Filipino word, edit this file.
 */
final class Translations {
    private Translations() {}

    private static final Map<String, String> EXACT = new HashMap<>();
    private static final List<Object[]> PATTERNS = new ArrayList<>();   // {Pattern, replacement}
    private static final List<String[]> FRAGMENTS = new ArrayList<>();  // {english, filipino}

    // helpers to add each kind of entry
    private static void e(String en, String fil) { EXACT.put(en, fil); }
    private static void p(String regex, String fil) { PATTERNS.add(new Object[]{Pattern.compile(regex, Pattern.DOTALL), fil}); }
    private static void f(String en, String fil) { FRAGMENTS.add(new String[]{en, fil}); }

    static {
        // Window titles
        e("StockPos | Sign In", "StockPos | Mag-sign In");
        e("StockPos | Home", "StockPos | Home");
        e("StockPos | Profile", "StockPos | Profile");
        e("StockPos | Settings", "StockPos | Settings");
        e("StockPos | Products", "StockPos | Mga Produkto");
        e("StockPos | Inventory", "StockPos | Imbentaryo");
        e("StockPos | Low Stock", "StockPos | Mababang Stock");
        e("StockPos | Point of Sale", "StockPos | Pagbebenta (POS)");
        e("StockPos | Sales History", "StockPos | Kasaysayan ng Benta");
        e("StockPos | Sales Performance", "StockPos | Pagganap ng Benta");
        p("^StockPos \\| Sign Up$", "StockPos | Mag-sign Up");
        p("^StockPos \\| Resources$", "StockPos | Mga Resource");

        // Common words / buttons
        e("All", "Lahat");
        e("Urgent", "Apurahan");
        e("Moderate", "Katamtaman");
        e("Save", "I-save");
        e("Cancel", "Kanselahin");
        e("Close", "Isara");
        e("Yes", "Oo");
        e("No", "Hindi");
        e("Delete", "Burahin");
        e("Edit", "I-edit");
        e("Refresh", "I-refresh");
        e("Information", "Impormasyon");
        e("Confirmation", "Kumpirmasyon");
        e("Warning", "Babala");
        e("Name", "Pangalan");
        e("Category", "Kategorya");
        e("Price", "Presyo");
        e("Stock", "Stock");
        e("Change", "Sukli");
        e("Note:", "Paalala:");
        e("No content in table", "Walang laman ang talahanayan");

        // Sign in / sign up
        e("Welcome to StockPos", "Maligayang pagdating sa StockPos");
        e("Welcome back", "Maligayang pagbabalik");
        e("Simple sales and inventory management", "Simpleng pamamahala ng benta at imbentaryo");
        e("Sign in to manage your store.", "Mag-sign in para pamahalaan ang iyong tindahan.");
        e("Sign In", "Mag-sign In");
        e("Username", "Username");
        e("Password", "Password");
        e("Enter username", "Ilagay ang username");
        e("Enter password", "Ilagay ang password");
        e("Don't have an account?", "Wala ka pang account?");
        e("Create one", "Gumawa ng isa");
        e("Create your account", "Gawin ang iyong account");
        e("Set up your StockPos login.", "I-set up ang iyong StockPos login.");
        e("Email (optional)", "Email (opsyonal)");
        e("Confirm password", "Kumpirmahin ang password");
        e("Choose a username", "Pumili ng username");
        e("At least 4 characters", "Hindi bababa sa 4 na karakter");
        e("Re-enter password", "Ilagay muli ang password");
        e("Create Account", "Gumawa ng Account");
        e("Already registered?", "Rehistrado ka na ba?");
        e("Back to sign in", "Bumalik sa pag-sign in");
        e("Enter your username and password.", "Ilagay ang iyong username at password.");
        e("Incorrect login. Create an account first if this is your first use.",
                "Maling login. Gumawa muna ng account kung ito ang unang beses mong gagamit.");
        e("Username must be at least 3 characters.", "Dapat hindi bababa sa 3 karakter ang username.");
        e("Password must be at least 4 characters.", "Dapat hindi bababa sa 4 na karakter ang password.");
        e("Passwords do not match.", "Hindi magkapareho ang mga password.");
        e("That username is already registered.", "Nakarehistro na ang username na iyon.");
        f("Could not read local account data: ", "Hindi mabasa ang lokal na datos ng account: ");
        f("Signed in, but the next screen failed to open: ", "Naka-sign in na, pero hindi nabuksan ang susunod na screen: ");
        f("Could not save account: ", "Hindi ma-save ang account: ");

        // Home
        e("Manage products, record sales and track stock in one place", "Pamahalaan ang mga produkto, itala ang benta at subaybayan ang stock sa iisang lugar");
        e("OVERVIEW", "PANGKALAHATANG-TANAW");
        e("Products", "Mga Produkto");
        e("Product", "Produkto");
        e("Sales", "Benta");
        e("Inventory", "Imbentaryo");
        e("Orders", "Mga Order");
        e("Order", "Order");
        e("Performance", "Pagganap");
        e("Profile", "Profile");
        e("Settings", "Settings");
        e("Home", "Home");
        e("\u2190 Home", "\u2190 Home");
        e("Resources", "Mga Resource");
        e("Log out", "Mag-log out");
        e("POINT OF SALE", "PAGBEBENTA (POS)");
        e("Point of Sale", "Pagbebenta (POS)");
        e("SALES HISTORY", "KASAYSAYAN NG BENTA");
        e("Sales History", "Kasaysayan ng Benta");
        e("Recent sales", "Mga kamakailang benta");
        e("All recorded sales", "Lahat ng naitalang benta");
        e("Add, edit and monitor stock levels for every item", "Magdagdag, mag-edit at magbantay ng stock ng bawat aytem");
        e("Low-stock review", "Pagsusuri ng mababang stock");
        e("Items at 5 units or fewer that may need restocking", "Mga aytem na 5 piraso o mas kaunti na maaaring kailangang i-restock");
        e("Low-stock products and resources that need restocking", "Mga produktong at resource na mababa ang stock at kailangang i-restock");
        e("StockPos account", "StockPos account");
        f(" products registered", " produkto ang nakarehistro");
        f(" item(s) low on stock", " aytem ang mababa na ang stock");
        p("^(\\d+) urgent$", "$1 apurahan");
        p("^(\\d+) moderate$", "$1 katamtaman");
        p("^Welcome to (.+)$", "Maligayang pagdating sa $1");

        // Products
        e("+ Add Product", "+ Magdagdag ng Produkto");
        e("Your product catalog", "Ang iyong katalogo ng produkto");
        e("Search Product", "Maghanap ng Produkto");
        e("Sort: ID", "Ayusin: ID");
        e("Sort: Name (A-Z)", "Ayusin: Pangalan (A-Z)");
        e("Sort: Price (low-high)", "Ayusin: Presyo (mababa-mataas)");
        e("Sort: Stock (low-high)", "Ayusin: Stock (mababa-mataas)");
        e("Add product", "Magdagdag ng produkto");
        e("Enter product details", "Ilagay ang detalye ng produkto");
        e("Product name", "Pangalan ng produkto");
        e("Choose or type a category", "Pumili o mag-type ng kategorya");
        e("Price (PHP)", "Presyo (PHP)");
        e("Stock quantity", "Dami ng stock");
        e("Product name is required.", "Kailangan ang pangalan ng produkto.");
        e("Price and stock must not be negative.", "Hindi maaaring negatibo ang presyo at stock.");
        e("Cannot add product", "Hindi maidagdag ang produkto");
        e("Enter a valid price and whole-number stock quantity.", "Maglagay ng tamang presyo at buong bilang para sa stock.");
        e("No products found.", "Walang nakitang produkto.");
        e("Out of stock", "Walang stock");
        e("Edit product", "I-edit ang produkto");
        e("Price must be above 0 and stock cannot be negative.", "Dapat higit sa 0 ang presyo at hindi maaaring negatibo ang stock.");
        e("Cannot save changes", "Hindi ma-save ang mga pagbabago");
        e("Delete product", "Burahin ang produkto");
        p("^Urgent: (\\d+) left$", "Apurahan: $1 na lang");
        p("^Low: (\\d+) left$", "Mababa: $1 na lang");
        p("^In stock: (\\d+)$", "May stock: $1");
        p("^Delete (.+)\\? This cannot be undone\\.$", "Burahin ang $1? Hindi na ito maibabalik.");

        // Point of sale
        e("Select a product to add it to the cart.", "Pumili ng produkto para idagdag sa cart.");
        e("Search product or ID", "Maghanap ng produkto o ID");
        e("Add by ID", "Idagdag gamit ang ID");
        e("Current Sale", "Kasalukuyang Benta");
        e("Payment method", "Paraan ng pagbabayad");
        e("Amount received (cash)", "Natanggap na halaga (cash)");
        e("Leave blank for exact payment", "Iwanang blangko kung eksakto ang bayad");
        e("Clear Cart", "Alisin Lahat sa Cart");
        e("Complete Sale", "Tapusin ang Benta");
        e("Hold Sale", "I-hold ang Benta");
        e("Resume Held", "Ituloy ang Naka-hold");
        e("Undo Last", "I-undo ang Huli");
        e("+ Add", "+ Idagdag");
        e("+ Add to queue", "+ Idagdag sa pila");
        e("Stock limit", "Limitasyon ng stock");
        e("Cart quantity cannot exceed available stock.", "Hindi maaaring lumampas sa available na stock ang dami sa cart.");
        e("Not enough stock available.", "Kulang ang available na stock.");
        e("Nothing to undo", "Walang i-u-undo");
        e("No recently added item to remove.", "Walang kamakailang idinagdag na aytem na aalisin.");
        e("Empty sale", "Walang laman ang benta");
        e("Add items before holding a sale.", "Magdagdag ng aytem bago i-hold ang benta.");
        e("Sale held", "Naka-hold ang benta");
        e("Cart not empty", "May laman pa ang cart");
        e("Complete, hold or clear the current sale first.", "Tapusin, i-hold o alisin muna ang kasalukuyang benta.");
        e("No held sales", "Walang naka-hold na benta");
        e("There are no pending transactions.", "Walang nakabinbing transaksyon.");
        e("Add at least one product before completing the sale.", "Magdagdag ng kahit isang produkto bago tapusin ang benta.");
        e("Stock changed", "Nagbago ang stock");
        e("One or more products no longer have enough stock.", "May isa o higit pang produkto na kulang na ang stock.");
        e("Payment recorded", "Naitala ang bayad");
        e("Save failed", "Hindi na-save");
        e("Invalid amount", "Maling halaga");
        e("Not enough cash", "Kulang ang cash");
        e("The amount received is less than the total.", "Mas mababa ang natanggap na halaga kaysa sa kabuuan.");
        e("Enter the cash received as a number.", "Ilagay bilang numero ang natanggap na cash.");
        p("^(\\d+) item\\(s\\)  \\|  (\\d+) held$", "$1 aytem  |  $2 naka-hold");
        p("^(\\d+) product\\(s\\) found\\. Select an item to add it to the sale\\.$", "$1 produkto ang nakita. Pumili ng aytem para idagdag sa benta.");
        p("^(.+) is unavailable\\.$", "Hindi available ang $1.");
        p("^(\\d+) held sale\\(s\\) waiting\\.$", "$1 naka-hold na benta ang naghihintay.");
        p("^Short (.+)$", "Kulang ng $1");
        f("Sale completed successfully.", "Matagumpay na natapos ang benta.");
        f("Receipt: ", "Resibo: ");
        f("Total: ", "Kabuuan: ");
        f("Received: ", "Natanggap: ");
        f("Change: ", "Sukli: ");
        f("Could not save this sale: ", "Hindi ma-save ang benta na ito: ");

        // Low stock / orders
        e("Mark as Restocked", "Markahang Na-restock");
        e("Restock", "I-restock");
        e("Restocked", "Na-restock");
        e("Stock updated", "Na-update ang stock");
        e("Auto-remove all", "Auto-remove lahat");
        e("Auto-remove all: ON", "Auto-remove lahat: NAKA-ON");
        e("Auto-remove: ON", "Auto-remove: NAKA-ON");
        e("Auto-remove is now ON for all items. Each item will disappear from Low Stock once its quantity is above the reorder level.",
                "Naka-ON na ang auto-remove para sa lahat ng aytem. Mawawala ang bawat aytem sa Mababang Stock kapag lumampas na ang dami nito sa antas ng reorder.");
        e("Auto-remove is now OFF for all items.", "Naka-OFF na ang auto-remove para sa lahat ng aytem.");
        e("Auto-remove when stocked", "Awtomatikong aalisin kapag may stock na");
        e("Automatic removal", "Awtomatikong pag-alis");
        e("This item will disappear from Low Stock when its quantity exceeds the reorder level.",
                "Mawawala ang aytem na ito sa Mababang Stock kapag lumampas ang dami nito sa antas ng reorder.");
        e("Use Mark as Restocked to update product or resource quantities.",
                "Gamitin ang Markahang Na-restock para i-update ang dami ng produkto o resource.");
        e("Quantity received:", "Dami na natanggap:");
        e("Invalid quantity", "Maling dami");
        e("Please enter a quantity greater than zero.", "Maglagay ng dami na higit sa zero.");
        e("Please enter a valid whole number.", "Maglagay ng tamang buong bilang.");
        e("No low-stock products or resources found.", "Walang nakitang produkto o resource na mababa ang stock.");
        e("Urgent restock", "Apurahang restock");
        e("Low stock", "Mababang stock");
        e("!Low stock", "!Mababang stock");
        p("^Restock (.+)$", "I-restock ang $1");
        p("^(.+) has been removed from Low Stock\\.$", "Naalis na ang $1 sa Mababang Stock.");
        p("^(.+) still needs more stock\\.$", "Kailangan pa ng $1 ng dagdag na stock.");
        f("Product \u00B7 ", "Produkto \u00B7 ");
        f("Current stock: ", "Kasalukuyang stock: ");
        f("Reorder level: ", "Antas ng reorder: ");

        // Resources
        e("+ Add Resource", "+ Magdagdag ng Resource");
        e("Store resources", "Mga resource ng tindahan");
        e("Search Resource", "Maghanap ng Resource");
        e("Supplies you use up in the shop but do not sell, like receipt paper, bags and tape",
                "Mga gamit na nauubos sa tindahan pero hindi ibinebenta, tulad ng papel ng resibo, supot at tape");
        e("Add Resource", "Magdagdag ng Resource");
        e("Add a new store resource", "Magdagdag ng bagong resource ng tindahan");
        e("Resource name:", "Pangalan ng resource:");
        e("Resource unit", "Yunit ng resource");
        e("Unit (pcs, rolls, packs, etc.):", "Yunit (pcs, rolyo, pakete, atbp.):");
        e("Current quantity", "Kasalukuyang dami");
        e("Quantity:", "Dami:");
        e("Restocking level", "Antas ng pag-restock");
        e("Reorder level:", "Antas ng reorder:");
        e("Additional information", "Karagdagang impormasyon");
        e("Notes (optional):", "Mga tala (opsyonal):");
        e("Quantity and reorder level cannot be negative.", "Hindi maaaring negatibo ang dami at antas ng reorder.");
        e("Please enter valid whole numbers for quantity and reorder level.", "Maglagay ng tamang buong bilang para sa dami at antas ng reorder.");
        e("No resources found.", "Walang nakitang resource.");
        e("Stock available", "May available na stock");
        e("Notes: None", "Mga tala: Wala");
        e("Add Stock", "Dagdagan ang Stock");
        e("Edit Stock", "I-edit ang Stock");
        e("Quantity to add:", "Dami na idadagdag:");
        e("New current quantity:", "Bagong kasalukuyang dami:");
        e("Stock quantity cannot be negative.", "Hindi maaaring negatibo ang dami ng stock.");
        e("Delete Resource", "Burahin ang Resource");
        e("This resource will be removed from your Resources list.", "Aalisin ang resource na ito sa iyong listahan ng Mga Resource.");
        e("Invalid Input", "Maling Input");
        p("^(\\d+) resource\\(s\\)$", "$1 resource");
        p("^Add stock for (.+)$", "Magdagdag ng stock para sa $1");
        p("^Edit current stock for (.+)$", "I-edit ang kasalukuyang stock para sa $1");
        p("^Delete (.+)\\?$", "Burahin ang $1?");
        p("^Notes: (.+)$", "Mga tala: $1");
        p("^Edit (.+)$", "I-edit ang $1");

        // Inventory
        e("Stock overview", "Pangkalahatang-tanaw ng stock");
        e("Low-stock items and how many to restock", "Mga aytem na mababa ang stock at kung ilan ang dapat i-restock");
        e("Total items", "Kabuuang aytem");
        e("Stock value", "Halaga ng stock");
        e("Items to restock", "Aytem na dapat i-restock");
        e("Units needed", "Kailangang piraso");
        e("All products are well stocked.", "Sapat ang stock ng lahat ng produkto.");
        p("^Need: (\\d+) more$", "Kailangan: $1 pa");
        p("^Target (\\d+)$", "Target: $1");

        // Profile picture
        e("Change photo", "Palitan ang larawan");
        e("Remove photo", "Alisin ang larawan");
        e("Choose a profile picture", "Pumili ng larawan ng profile");
        e("Images", "Mga Larawan");
        e("Invalid image", "Maling larawan");
        e("Please choose a PNG, JPG or GIF image.", "Pumili ng PNG, JPG o GIF na larawan.");
        e("Could not save photo", "Hindi ma-save ang larawan");

        // Sales history
        e("Completed sales saved by StockPos", "Mga natapos na benta na sinave ng StockPos");
        e("Receipt ID", "Resibo ID");
        e("Date / Time", "Petsa / Oras");
        e("Items", "Mga Aytem");
        e("Payment", "Bayad");
        e("Total", "Kabuuan");
        f("Total recorded sales: ", "Kabuuang naitalang benta: ");
        f("Transactions: ", "Mga transaksyon: ");

        // Performance
        e("Sales Performance", "Pagganap ng Benta");
        e("A visual overview of your store's sales activity", "Biswal na pangkalahatang-tanaw ng benta ng iyong tindahan");
        e("TODAY'S SALES", "BENTA NGAYONG ARAW");
        e("THIS MONTH", "NGAYONG BUWAN");
        e("TOTAL", "KABUUAN");
        e("TRANSACTIONS", "MGA TRANSAKSYON");
        e("AVERAGE SALE", "KARANIWANG BENTA");
        e("Recorded for today", "Naitala para sa araw na ito");
        e("Month-to-date revenue", "Kita ngayong buwan");
        e("All-time recorded sales", "Lahat ng naitalang benta sa buong panahon");
        f("All-time recorded sales: ", "Lahat ng naitalang benta sa buong panahon: ");
        e("Total recorded sales", "Kabuuang naitalang benta");
        e("Average per transaction", "Karaniwan kada transaksyon");
        e("Best-selling products", "Mga pinakamabentang produkto");
        e("Ranked by units sold in recorded transactions", "Niraranggo ayon sa bilang ng naibentang piraso sa mga naitalang transaksyon");
        e("TOP 10", "TOP 10");
        e("Units Sold", "Naibentang Piraso");
        e("Updated just now", "Na-update ngayon lang");
        e("Report details", "Detalye ng ulat");
        e("Reporting period", "Panahon ng ulat");
        e("Today and current month", "Ngayong araw at kasalukuyang buwan");
        e("Data source", "Pinagmulan ng datos");
        e("How to use this report", "Paano gamitin ang ulat na ito");
        e("Export Report", "I-export ang Ulat");
        e("Best-seller ranking is calculated from the item summaries saved with completed sales.",
                "Kinukuwenta ang ranggo ng pinakamabenta mula sa mga buod ng aytem na naka-save kasama ng mga natapos na benta.");
        e("Complete a sale to populate product rankings.", "Tapusin ang isang benta para lumabas ang ranggo ng mga produkto.");
        e("Use the summary cards to review sales totals, then check the ranking to see which products sold the most. Refresh after recording new sales.",
                "Gamitin ang mga summary card para suriin ang kabuuang benta, pagkatapos tingnan ang ranggo para makita kung aling mga produkto ang pinakamabenta. I-refresh pagkatapos magtala ng bagong benta.");
        e("No item-level sales data is available yet. Complete a sale to populate this ranking.",
                "Wala pang datos ng benta kada aytem. Tapusin ang isang benta para lumabas ang ranggong ito.");
        e("Save Sales Performance Report", "I-save ang Ulat ng Pagganap ng Benta");
        e("Text Report (*.txt)", "Ulat na Teksto (*.txt)");
        e("Report saved", "Na-save ang ulat");
        e("Export failed", "Hindi na-export");
        p("^Showing (\\d+) product\\(s\\), ranked by recorded units sold\\.$", "Ipinapakita ang $1 produkto, niraranggo ayon sa naitalang naibentang piraso.");
        p("^Updated (.+)$", "Na-update noong $1");
        f("Sales report saved to:", "Na-save ang ulat ng benta sa:");
        f("Could not save the report: ", "Hindi ma-save ang ulat: ");
        // text report file
        f("STOCKPOS \u2014 SALES PERFORMANCE REPORT", "STOCKPOS \u2014 ULAT NG PAGGANAP NG BENTA");
        f("Generated: ", "Ginawa noong: ");
        f("Today's sales: ", "Benta ngayong araw: ");
        f("This month's sales: ", "Benta ngayong buwan: ");
        f("Average transaction: ", "Karaniwang transaksyon: ");
        f("BEST-SELLING PRODUCTS (by recorded units)", "MGA PINAKAMABENTANG PRODUKTO (ayon sa naitalang piraso)");
        f("No item-level sales data available yet. Complete a sale to populate this section.", "Wala pang datos ng benta kada aytem. Tapusin ang isang benta para lumabas ang seksyong ito.");
        f("Note: Product ranking is derived from item summaries stored in completed sales.", "Paalala: Ang ranggo ng produkto ay kinukuha mula sa mga buod ng aytem sa mga natapos na benta.");
        f(" unit(s)", " piraso");

        // Settings
        e("STORE & ACCOUNT", "TINDAHAN AT ACCOUNT");
        e("APP", "APP");
        e("Manage your store, account and preferences", "Pamahalaan ang iyong tindahan, account at mga kagustuhan");
        e("Notification", "Mga Abiso");
        e("Account & Security", "Account at Seguridad");
        e("Business Information", "Impormasyon ng Negosyo");
        e("System Preferences", "Mga Kagustuhan ng Sistema");
        e("Languages", "Mga Wika");
        e("Help & Support", "Tulong at Suporta");
        e("Log Out", "Mag-log Out");
        e("Are you sure you want to log out?", "Sigurado ka bang gusto mong mag-log out?");
        e("You will return to the sign-in screen.", "Babalik ka sa screen ng pag-sign in.");
        e("Show low-stock alerts on the Home screen", "Ipakita ang mga alerto ng mababang stock sa Home screen");
        e("Low-stock level (units or fewer)", "Antas ng mababang stock (piraso o mas kaunti)");
        e("This level is also used by the Low Stock / Order screen.", "Ginagamit din ang antas na ito sa screen ng Mababang Stock / Order.");
        e("No signed-in account found. Please log out and sign in again.", "Walang nakitang naka-sign in na account. Mag-log out at mag-sign in muli.");
        e("Current password", "Kasalukuyang password");
        e("New password (at least 4 characters)", "Bagong password (hindi bababa sa 4 na karakter)");
        e("Confirm new password", "Kumpirmahin ang bagong password");
        e("Change password", "Palitan ang password");
        e("Current password is incorrect.", "Mali ang kasalukuyang password.");
        e("New password must be at least 4 characters.", "Dapat hindi bababa sa 4 na karakter ang bagong password.");
        e("New passwords do not match.", "Hindi magkapareho ang mga bagong password.");
        e("Your password was changed.", "Napalitan na ang iyong password.");
        e("Store name", "Pangalan ng tindahan");
        e("Address", "Address");
        e("e.g. Maria's Sari-Sari Store", "hal. Sari-Sari Store ni Maria");
        e("Street, city", "Kalye, lungsod");
        e("Appearance", "Hitsura");
        e("Default payment method at Point of Sale", "Default na paraan ng pagbabayad sa Point of Sale");
        e("Currency: Philippine Peso (\u20B1)", "Pera: Philippine Peso (\u20B1)");
        e("Choose the language used in the app.", "Piliin ang wika na gagamitin sa app.");
        e("\u2022 Point of Sale \u2013 record customer purchases", "\u2022 Pagbebenta (POS) \u2013 itala ang mga binili ng customer");
        e("\u2022 Products \u2013 add items and update stock", "\u2022 Mga Produkto \u2013 magdagdag ng aytem at mag-update ng stock");
        e("\u2022 Low Stock \u2013 review items to restock", "\u2022 Mababang Stock \u2013 suriin ang mga aytem na kailangang i-restock");
        e("\u2022 Performance \u2013 see sales totals and best sellers", "\u2022 Pagganap \u2013 tingnan ang kabuuang benta at mga pinakamabenta");
        f("signed in as ", "naka-sign in bilang ");
        f("Signed in as: ", "Naka-sign in bilang: ");
        f("Products registered: ", "Mga nakarehistrong produkto: ");
        f("Transactions recorded: ", "Mga naitalang transaksyon: ");
        f("Could not save: ", "Hindi ma-save: ");

        // Longest English text first (longer fragments are replaced before shorter ones)
        List<String[]> longestFirst = Algorithms.sort(FRAGMENTS, (a, b) -> {
            int c = Integer.compare(b[0].length(), a[0].length());
            return c != 0 ? c : a[0].compareTo(b[0]);
        });
        FRAGMENTS.clear();
        FRAGMENTS.addAll(longestFirst);
    }

    /** Returns the Filipino text, or the same text if nothing matches. */
    static String toFilipino(String text) {
        if (text == null || text.isBlank()) return text;
        // 1) exact text
        String hit = EXACT.get(text);
        if (hit != null) return hit;
        // same lookup with spaces trimmed
        String trimmed = text.strip();
        if (!trimmed.equals(text)) {
            hit = EXACT.get(trimmed);
            if (hit != null) return hit;
        }
        // 2) whole text patterns
        for (Object[] pr : PATTERNS) {
            Matcher m = ((Pattern) pr[0]).matcher(text);
            if (m.matches()) return m.replaceFirst((String) pr[1]);
        }
        // 3) fragments inside longer text
        String out = text;
        for (String[] fr : FRAGMENTS) {
            if (out.contains(fr[0])) out = out.replace(fr[0], fr[1]);
        }
        return out;
    }
}