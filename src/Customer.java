public class Customer {
    private String nicOrPassport;
    private String name;
    private String contactNumber;
    private String email;

    public Customer(String nicOrPassport, String name,
                    String contactNumber, String email) {
        this.nicOrPassport = nicOrPassport;
        this.name = name;
        this.contactNumber = contactNumber;
        this.email = email;
    }

    public String getNicOrPassport() { return nicOrPassport; }
    public String getName() { return name; }
    public String getContactNumber() { return contactNumber; }
    public String getEmail() { return email; }

    public String toString() {
        return name + " (" + nicOrPassport + "), Tel: " +
                contactNumber + ", Email: " + email;
    }
}
