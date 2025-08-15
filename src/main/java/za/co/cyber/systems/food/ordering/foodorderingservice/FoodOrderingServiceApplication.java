package za.co.cyber.systems.food.ordering.foodorderingservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.context.annotation.Bean;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.filter.CorsFilter;
import za.co.cyber.systems.food.ordering.foodorderingservice.model.*;
import za.co.cyber.systems.food.ordering.foodorderingservice.repo.IFoodOrderingServiceRepository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@SpringBootApplication
@ServletComponentScan
public class FoodOrderingServiceApplication {// implements CommandLineRunner {

	@Autowired
	private IFoodOrderingServiceRepository foodOrderingServiceRepository;

	public static void main(String[] args) {
		SpringApplication.run(FoodOrderingServiceApplication.class, args);
		System.out.println("App Running! "+FoodOrderingServiceApplication.class.getName());
	}

	@Bean
	public CorsFilter corsFilter() {
		CorsConfiguration corsConfiguration = new CorsConfiguration();
		corsConfiguration.setAllowCredentials(true);
		corsConfiguration.setAllowedOrigins(Arrays.asList("http://localhost:4200"));
		corsConfiguration.setAllowedHeaders(Arrays.asList("Origin", "Access-Control-Allow-Origin", "Content-Type", "Accept", "Authorization", "Origin, Accept", "X-Requested-With", "Access-Control-Request-Method", "Access-Control-Request-Headers"));
		corsConfiguration.setExposedHeaders(Arrays.asList("Origin", "Content-Type", "Accept", "Authorization", "Access-Control-Allow-Origin", "Access-Control-Allow-Origin", "Access-Control-Allow-Credentials"));
		corsConfiguration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));

		org.springframework.web.cors.UrlBasedCorsConfigurationSource urlBasedCorsConfigurationSource = new org.springframework.web.cors.UrlBasedCorsConfigurationSource();
		urlBasedCorsConfigurationSource.registerCorsConfiguration("/**", corsConfiguration);
		return new CorsFilter(urlBasedCorsConfigurationSource);
	}
}

	/*@Override
	public void run(String... args) throws Exception {

		//saveMenuAndMenuItem();

         saveOrder(retrieveMenuAndMenuItem(),"THISTESTORDERNAME");
	}

	String  retrieveMenuAndMenuItem(){
		Optional<Menu> menu = foodOrderingServiceRepository.findMenuByName("Chips");
		String subMenu= menu.get().getMenuItemLine().getItemName();
		double price = menu.get().getMenuItemLine().getItemPrice();
		String id = menu.get().getMenuItemLine().getId();

		Optional<MenuItemLine> mil = foodOrderingServiceRepository.findMenuItemLineById(id);
		System.out.println(menu.toString());
		System.out.println(subMenu +" R"+price);
		System.out.println(mil.toString());
		return  mil.get().getId();
	}

    void saveMenuAndMenuItem(){
		MenuItemLine menuItemLine = new MenuItemLine("Full Packet Chips",20);
		Menu menu = new Menu("Chips","Chips menu",false,menuItemLine);

		foodOrderingServiceRepository.saveMenuItemLine(menuItemLine);
		foodOrderingServiceRepository.saveMenu(menu);

		MenuItemLine menuItemLine1 = new MenuItemLine("French, Cheese",24);
		Menu menu1 = new Menu("Kota","Kota menu",false,menuItemLine);

		foodOrderingServiceRepository.saveMenuItemLine(menuItemLine1);
		foodOrderingServiceRepository.saveMenu(menu1);

		System.out.println("Menu and MenuItem saved");
	}

	void saveOrder(String id,String name){
		OrderStatus orderStatus = OrderStatus.NEW;
		Optional<MenuItemLine> mil = foodOrderingServiceRepository.findMenuItemLineById(id);

		OrderItem orderItem = new OrderItem(name,mil.get());

		List<OrderItem> listOfOrderItem = new ArrayList();
		listOfOrderItem.add(orderItem);
		Order order = new Order(1,mil.get().getItemPrice(), orderStatus,listOfOrderItem);

		foodOrderingServiceRepository.saveOrderItem(orderItem);
		foodOrderingServiceRepository.saveOrder(order);

	}
*/





