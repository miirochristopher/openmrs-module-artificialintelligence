/**
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */

package org.openmrs.module.artificialintelligence;

import org.apache.commons.lang3.StringUtils;
import org.openmrs.api.AdministrationService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.ai.ollama.api.OllamaModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Contains module's config.
 */
@Configuration("artificialintelligence.ArtificialIntelligenceConfig")
public class ArtificialIntelligenceConfig {
	
	@Autowired
	@Qualifier("adminService")
	private AdministrationService adminService;
	
	public final static String MODULE_PRIVILEGE = "Artificial Intelligence Privilege";
	
	private String ollamaBaseUrl = System.getenv("OLLAMA_BASE_URL");
	
	private String ollamaChatModel = System.getenv("OLLAMA_CHAT_MODEL");
	
	private String modelTemperature = System.getenv("MODEL_TEMPERATURE");
	
	@Bean
	public OllamaApi ollamaApi() {
		if (StringUtils.isEmpty(ollamaBaseUrl)) {
			ollamaBaseUrl = adminService.getGlobalProperty("artificialintelligence.ollamaBaseUrl");
		}
		return OllamaApi.builder().baseUrl(ollamaBaseUrl).build();
	}
	
	@Bean
	public OllamaChatModel ollamaChatModel(OllamaApi ollamaApi) {
		if (StringUtils.isEmpty(ollamaChatModel)) {
			ollamaChatModel = adminService.getGlobalProperty("artificialintelligence.ollamaChatModel");
		}
		if (StringUtils.isEmpty(modelTemperature)) {
			modelTemperature = adminService.getGlobalProperty("artificialintelligence.modelTemperature");
		}
		double DEFAULT_MODEL_TEMPERATURE = 0.7;
		return OllamaChatModel
		        .builder()
		        .ollamaApi(ollamaApi)
		        .defaultOptions(
		            OllamaChatOptions
		                    .builder()
		                    .model(ollamaChatModel != null ? ollamaChatModel : OllamaModel.LLAMA3_2_1B.getName())
		                    .temperature(
		                        modelTemperature != null ? Double.parseDouble(modelTemperature) : DEFAULT_MODEL_TEMPERATURE)
		                    .build()).build();
	}
	
	@Bean
	public ChatClient ollamaChatClient(OllamaChatModel chatModel) {
		return ChatClient.create(chatModel);
	}
}
