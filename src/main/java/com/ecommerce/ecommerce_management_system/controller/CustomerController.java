package com.ecommerce.ecommerce_management_system.controller;

import java.util.Map;
import com.ecommerce.ecommerce_management_system.entity.Customer;
import com.ecommerce.ecommerce_management_system.repository.CustomerRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

    @RestController
    @RequestMapping("/customers")
    public class CustomerController {

        private final CustomerRepository customerRepository;

        public CustomerController(CustomerRepository customerRepository) {
            this.customerRepository = customerRepository;
        }

        @GetMapping
        public List<Customer> getAllCustomers() {
            return customerRepository.findAll();
        }
        @GetMapping("/{id}")
        public Customer getCustomerById(@PathVariable Long id) {
            return customerRepository.findById(id).orElseThrow();
        }

        @PostMapping
        public Customer addCustomer(@RequestBody Customer customer) {
            return customerRepository.save(customer);
        }

        @PutMapping("/{id}")
        public Customer updateCustomer(
                @PathVariable Long id,
                @RequestBody Customer customer) {

            Customer existingCustomer =
                    customerRepository.findById(id).orElseThrow();

            existingCustomer.setName(customer.getName());
            existingCustomer.setEmail(customer.getEmail());
            existingCustomer.setPhone(customer.getPhone());

            return customerRepository.save(existingCustomer);
        }
        @PostMapping("/register")
        public Customer registerCustomer(@RequestBody Customer customer) {
            if (customer.getName() == null || customer.getName().isBlank()
                    || customer.getEmail() == null || customer.getEmail().isBlank()
                    || customer.getPhone() == null || customer.getPhone().isBlank()
                    || customer.getPasswordHash() == null
                    || customer.getPasswordHash().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Name, email, phone, and password are required."
                );
            }
                if (customerRepository.findByEmail(customer.getEmail()).isPresent()) {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "An account with this email already exists."
                    );
                }


            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            customer.setPasswordHash(encoder.encode(customer.getPasswordHash()));

            return customerRepository.save(customer);
        }

        @DeleteMapping("/{id}")
        public void deleteCustomer(@PathVariable Long id) {
            customerRepository.deleteById(id);
        }
        @PostMapping("/login")
        public Map<String, Object> loginCustomer(
                @RequestBody Map<String, String> credentials) {

            String email = credentials.get("email");
            String password = credentials.get("password");

            Customer customer = customerRepository.findByEmail(email)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.UNAUTHORIZED,
                            "Email or password is incorrect."
                    ));

            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

            if (!encoder.matches(password, customer.getPasswordHash())) {
                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Email or password is incorrect."
                );
            }

            return Map.of(
                    "message", "Login successful",
                    "customerId", customer.getId(),
                    "name", customer.getName()
            );
        }
    }

