package design.patterns.entities;

import java.util.Map;

import design.patterns.dal.Persistable;

public class User implements Persistable {

	@Override
	public String tableName() {
		return "users";
	}

	@Override
	public String idColumn() {
		return "user_id";
	}
	
	@Override
	public Map<String, String> columns() {
		return Map.of(
				"userId", "user_id",
				"username", "username",
				"email", "email",
				"firstName", "first_name",
				"lastName", "last_name",
				"password", "password",
				"phoneNumber", "phone_number",
				"address", "address"
		);
	}
	
	public Long userId;
	public String username;
	public String email;
	public String firstName;
	public String lastName;
	public String password;
	public String phoneNumber;
	public String address;
	
	public User() {}
	

    private User(UserBuilder builder) {
    	this.userId = builder.userId;
        this.username = builder.username;
        this.email = builder.email;
        this.firstName = builder.firstName;
        this.lastName = builder.lastName;
        this.password = builder.password;
        this.phoneNumber = builder.phoneNumber;
        this.address = builder.address;
    }
	
	public Long getUserId() {
		return userId;
	}

	public String getUsername() {
		return username;
	}


	public String getEmail() {
		return email;
	}


	public String getFirstName() {
		return firstName;
	}


	public String getLastName() {
		return lastName;
	}


	public String getPassword() {
		return password;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}


	public String getAddress() {
		return address;
	}


	@Override
	public String toString() {
		return "User [userId=" + userId + ", username=" + username + ", email=" + email + ", firstName=" + firstName
				+ ", lastName=" + lastName + ", password=" + password + ", phoneNumber=" + phoneNumber + ", address="
				+ address + "]"+ "\n";
	}
	
	public static class UserBuilder {
		private Long userId;
		private String username;
		private String email;
		private String firstName;
		private String lastName;
		private String password;
		private String phoneNumber;
		private String address;
		
		public UserBuilder userId(Long userId) {
			this.userId = userId;
			return this;
		}

		public UserBuilder username(String username) {
			this.username = username;
			return this;
		}

		public UserBuilder email(String email) {
			this.email = email;
			return this;
		}

		public UserBuilder firstName(String firstName) {
			this.firstName = firstName;
			return this;
		}

		public UserBuilder lastName(String lastName) {
			this.lastName = lastName;
			return this;
		}

		public UserBuilder password(String password) {
			this.password = password;
			return this;
		}

		public UserBuilder phoneNumber(String phoneNumber) {
			this.phoneNumber = phoneNumber;
			return this;
		}

		public UserBuilder address(String address) {
			this.address = address;
			return this;
		}

		public User build() {
			return new User(this);
		}
	}

}