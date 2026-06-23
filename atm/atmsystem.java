import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Scanner;

public class atmsystem {

  private HashMap<String, Account> accounts = new HashMap<>();

  Scanner sc = new Scanner(System.in);

  public atmsystem() {
    accounts.put("1001", new Account("1001", "1111", 50000));
    accounts.put("1002", new Account("1002", "7777", 7000));
    accounts.put("1003", new Account("1003", "3333", 30000));

  }

  public void createAccount(){
              System.out.println("Enter account number :");
              String accNo = sc.next();

              if(accounts.containsKey(accNo)){
                System.out.println("Account already Exist");
                return;
              }

              System.out.println("Enter pin :");
              String pin = sc.next();

              System.out.println("Enter initial deposit :" );
              Double balance = sc.nextDouble();

              accounts.put(accNo,new Account(accNo, pin, balance));

              System.out.println("Account added successfully!");

              try{
                Class.forName("com.mysql.cj.jdbc.Driver");
                Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/atm_db", "kk", "mypass");
                String sql = "INSERT INTO accounts (account_number,pin, balance) VALUES(?,?,?)";

                PreparedStatement ps = con.prepareStatement(sql);

                ps.setString(1, accNo);
                ps.setString(2, pin);
                ps.setDouble(3, balance);

                ps.executeUpdate();
              }catch(Exception e){
                        e.printStackTrace();
              }

     }

  public Account login() {

    System.out.println("Enter your Account Number :");
    String accNo = sc.next();

    System.out.println("Enter pin :");
    String pin = sc.next();

    try {
      Class.forName("com.mysql.cj.jdbc.Driver");
      Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/atm_db", "kk", "mypass");
      String sql = "SELECT * FROM accounts WHERE account_number = ? AND pin = ?";

      PreparedStatement ps = con.prepareStatement(sql);

      ps.setString(1, accNo);
      ps.setString(2, pin);

      ResultSet rs = ps.executeQuery();

      if (rs.next()) {
        String accountnumber = rs.getString("account_number");
        String pinNo = rs.getString("pin");
        double balance = rs.getDouble("balance");

        Account acc = new Account(accountnumber, pinNo, balance);
        System.out.println("login successfull!");
        return acc;
      }

      System.out.println("Invalid Account number or pin!");

    } catch (Exception e) {
      e.printStackTrace();
    }
    return null;
  }

  public void updateBalance(Account acc) {
    try {
      Class.forName("com.mysql.cj.jdbc.Driver");
      Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/atm_db", "kk", "mypass");
      String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";

      PreparedStatement ps = con.prepareStatement(sql);

      ps.setDouble(1, acc.getBalance());
      ps.setString(2, acc.getAccountNumber());

      ps.executeUpdate();
    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  public void accMenu(Account acc) {

    while (true) {

      System.out.println("ATM menu \n 1. Balance \n 2. Deposit \n 3. Withdraw \n 4. Logout");
      System.out.println("Choose option");
      int choice = sc.nextInt();

      switch (choice) {

        case 1:
          System.out.println("Balance : " + acc.getBalance());
          break;

        case 2:

          System.out.println("Enter amount :");
          double dep = sc.nextDouble();
          acc.deposit(dep);

          updateBalance(acc);

          System.out.println("Amount deposited successfully !");
          break;

        case 3:

          System.out.println("Enter amount :");
          double wd = sc.nextDouble();

          if (acc.withdraw(wd)) {
            System.out.println("Amount withdraw successfull !");
          } else {
            System.out.println("Insufficient balance!");
          }

          updateBalance(acc);
          break;

        case 4:

          System.out.println("logged out!");
          return;

        default:
          System.out.println("invalid choice!");
          break;
      }

    }
  }

  public void start() {

    while (true) {
      System.out.println("ATM System");
      System.out.println("\n 1. Login \n 2. Create Account \n 3. Exit");
      
      System.out.println("Enter choice : ");
      int choice = sc.nextInt();
      switch (choice) {

        case 1:

          Account acc = login();
          if (acc != null) {
            accMenu(acc);
          }
          break;

        case 2:

          createAccount();
          break;

        case 3:
          System.out.println("Thank you");
          return;

        default:
          System.out.println("invalid choice!");
          break;
      }
    }
  }

}
