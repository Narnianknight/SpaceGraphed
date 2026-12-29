package com.spacegraphed.spacegraphed;

import com.spacegraphed.spacegraphed.data.Data;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpaceGraphedApplication {

	public static void main(String[] args) {
		Data.buildDataset();
		SpringApplication.run(SpaceGraphedApplication.class, args);
	}
}
