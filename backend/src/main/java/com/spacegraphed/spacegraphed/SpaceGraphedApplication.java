package com.spacegraphed.spacegraphed;

import com.spacegraphed.spacegraphed.data.Data;
import com.spacegraphed.spacegraphed.graph.AstronautGraph;
import com.spacegraphed.spacegraphed.util.VagueDate;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpaceGraphedApplication {

	public static AstronautGraph ag;
	public static VagueDate gcatLastUpdate = VagueDate.parse("0");

	public static void main(String[] args) {
		SpringApplication.run(SpaceGraphedApplication.class, args);
		ag = Data.buildDataset();
	}
}
