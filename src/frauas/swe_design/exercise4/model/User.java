package frauas.swe_design.exercise4.model;

public class User {
	private String name;
	private String email;
	private String phone;
	
	private static final String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
	private static final String phoneRegex = "^\\+?[0-9]{7,15}$";
	
	public User(String name, String email, String phone) {
		setName(name);
		setEmail(email);
		setPhone(phone);
	}
	
	public void setName(String name) {
		if(name == null || name.trim().isEmpty()) {
			throw new IllegalArgumentException("Error: Name cannot be empty!");
		}
		this.name = name;
	}
	
	public void setEmail(String email) {
		if(email == null || !email.matches(emailRegex)) {
			throw new IllegalArgumentException("Error: Invalid email format! (" + email + ")");
		}
		this.email = email;
	}
	
	public void setPhone(String phone) {
		if(phone == null || !phone.matches(phoneRegex)) {
			throw new IllegalArgumentException("Error: Invalid phone number! (" + phone + ")");
		}
		this.phone = phone;
	}
	
	public String getName() {
		return name;
	}
	
	public String getEmail() {
		return email;
	}
	
	public String getPhone() {
		return phone;
	}
	
	public String getContactDetails() {
		return "Name: " + getName() + ", Email: " + getEmail() + ", Phone: " + getPhone();
	}
	
	public static void main(String[] args) {
		User kaan = new User("kaan", "kaandeg@gmail.com", "1746605257");
		String kaan_info = kaan.getContactDetails();
		System.out.println(kaan_info);
	}
	
}
