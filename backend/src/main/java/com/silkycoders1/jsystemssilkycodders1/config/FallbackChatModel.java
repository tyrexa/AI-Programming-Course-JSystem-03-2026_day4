package com.silkycoders1.jsystemssilkycodders1.config;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;

import java.util.List;

public class FallbackChatModel implements ChatModel {

	@Override
	public ChatResponse call(Prompt prompt) {
		return new ChatResponse(List.of(new Generation(
				new AssistantMessage("I can help with the loan decision workflow. Use the loan application workspace to continue."))));
	}

	@Override
	public ChatOptions getDefaultOptions() {
		return ChatOptions.builder().build();
	}
}
