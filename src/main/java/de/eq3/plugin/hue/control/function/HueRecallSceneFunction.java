/**
 * Copyright 2014-2025 eQ-3 AG
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0.txt
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package de.eq3.plugin.hue.control.function;

import java.util.function.Function;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import de.eq3.plugin.hue.auth.HueLookupRequestHandler;
import de.eq3.plugin.hue.auth.model.HueBridge;
import de.eq3.plugin.hue.model.scene.SceneRecall;

import io.netty.handler.codec.http.HttpResponseStatus;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.client.WebClient;

public class HueRecallSceneFunction implements Function<HueBridge, Future<Void>> {

	private static final Logger logger = LogManager.getLogger(HueRecallSceneFunction.class);

	private final WebClient webClient;
	private final String sceneId;
	private final Vertx vertx;

	public HueRecallSceneFunction(WebClient webClient, String sceneId, Vertx vertx) {
		this.webClient = webClient;
		this.sceneId = sceneId;
		this.vertx = vertx;
	}

	@Override
	public Future<Void> apply(HueBridge bridge) {
		return Future.future(promise -> {

			String host = bridge.getLocalAddress();
			String endpoint = "/clip/v2/resource/scene/" + this.sceneId;
			JsonObject body = new JsonObject().put("recall", JsonObject.mapFrom(SceneRecall.active()));

			logger.trace("Recalling scene {} with body {}", sceneId, body);

			Future<String> address = HueLookupRequestHandler.getHueBridgeIp(bridge, host, vertx);

			address.onSuccess(url -> {
				this.webClient.put(url, endpoint)
						.putHeader("hue-application-key", bridge.getApplicationKey())
						.sendJsonObject(body, recallResponse -> {
							if (recallResponse.succeeded()) {
								if (recallResponse.result().statusCode() == HttpResponseStatus.OK.code()) {
									logger.debug("Successfully recalled scene {}", sceneId);
									promise.complete();
								} else {
									promise.fail("Unexpected response: Status=" + recallResponse.result().statusCode()
											+ " - Body=" + recallResponse.result().bodyAsString());
								}
							} else {
								bridge.setLastSuccessfullAddress(null);
								promise.fail(recallResponse.cause());
							}
						});
			});
		});
	}
}
