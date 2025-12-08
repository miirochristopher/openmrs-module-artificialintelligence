/**
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */

package org.openmrs.module.artificialintelligence.web.controller;

import org.openmrs.module.artificialintelligence.ArtificialIntelligenceConstants;
import org.openmrs.module.artificialintelligence.model.ArtificialIntelligenceChatRequest;
import org.openmrs.module.artificialintelligence.model.ArtificialIntelligenceChatResponse;
import org.openmrs.module.webservices.rest.web.RestConstants;
import org.openmrs.module.webservices.rest.web.v1_0.controller.MainResourceController;
import org.slf4j.Logger;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import static org.slf4j.LoggerFactory.getLogger;

@Controller
@RequestMapping(value = "/rest/" + RestConstants.VERSION_1
        + ArtificialIntelligenceConstants.ARTIFICIAL_INTELLIGENCE_MODULE_ID)
public class ArtificialIntelligenceRestController extends MainResourceController {
	
	private static final Logger log = getLogger(ArtificialIntelligenceRestController.class);
	
	@Autowired
	private ChatClient ollamaChatClient;
	
	/**
	 * Handles a chat request from a user.
	 * 
	 * @param request The chat request containing the user's message.
	 * @return A ResponseEntity containing the AI's response.
	 */
	@PostMapping("/chat")
	public ResponseEntity<?> chat(@RequestBody ArtificialIntelligenceChatRequest request) {
		if (request == null || request.getMessage() == null || request.getMessage().trim().isEmpty()) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}

		try {
			String aiResponse = ollamaChatClient.prompt()
					.user(request.getMessage())
					.call()
					.content();

			// Save the interaction to the database via your service layer (optional)
			// aiService.saveChatInteraction(request.getMessage(), aiResponse);

			ArtificialIntelligenceChatResponse response = new ArtificialIntelligenceChatResponse(aiResponse);
			return new ResponseEntity<>(response, HttpStatus.OK);

		} catch (Exception error) {
			log.error("Error during AI chat: {}", error.getMessage());
			return new ResponseEntity<>(error.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
}
