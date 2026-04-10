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

package de.eq3.plugin.hue.discovery.mapping;

import java.util.HashSet;
import java.util.Set;

import com.google.common.base.Converter;
import de.eq3.plugin.domain.features.IFeature;
import de.eq3.plugin.domain.features.Maintenance;
import de.eq3.plugin.domain.features.SwitchState;
import de.eq3.plugin.hue.model.scene.HueScene;
import de.eq3.plugin.serialization.DeviceType;

public final class HueSceneConverter extends Converter<HueScene, de.eq3.plugin.domain.device.Device> {

	public static final String SCENE_MODEL_ID = "hue-scene";

	private static final HueSceneConverter instance = new HueSceneConverter();

	private HueSceneConverter() {
	}

	public static HueSceneConverter getInstance() {
		return instance;
	}

	@Override
	protected de.eq3.plugin.domain.device.Device doForward(HueScene scene) {
		String name = scene.getMetadata() != null ? scene.getMetadata().getName() : scene.getId();

		Set<IFeature> features = new HashSet<>();
		features.add(new SwitchState(false));
		Maintenance maintenance = new Maintenance();
		maintenance.setUnreach(false);
		features.add(maintenance);

		return new de.eq3.plugin.domain.device.Device(
				scene.getId(),
				SCENE_MODEL_ID,
				name,
				null,
				DeviceType.SWITCH,
				features);
	}

	@Override
	protected HueScene doBackward(de.eq3.plugin.domain.device.Device device) {
		return null;
	}
}
