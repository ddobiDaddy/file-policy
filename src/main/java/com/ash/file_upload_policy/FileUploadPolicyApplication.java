package com.ash.file_upload_policy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class FileUploadPolicyApplication {

	public static void main(String[] args) {
		SpringApplication.run(FileUploadPolicyApplication.class, args);
	}

}
