package bhavesh.com.UsedCars.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import bhavesh.com.UsedCars.Entity.Setting;
import bhavesh.com.UsedCars.Repository.SettingRepository;

@Service
public class SettingServices {

	@Autowired
	private SettingRepository settingRepo;

	public String get(String key, String defaultValue) {
		return settingRepo.findBySettingKey(key)
				.map(Setting::getSettingValue)
				.orElse(defaultValue);
	}

	public double getDouble(String key, double defaultValue) {
		try {
			return Double.parseDouble(get(key, String.valueOf(defaultValue)));
		} catch (NumberFormatException e) {
			return defaultValue;
		}
	}

	public Setting set(String key, String value) {
		Setting setting = settingRepo.findBySettingKey(key).orElse(null);
		if (setting == null) {
			setting = new Setting();
			setting.setSettingKey(key);
		}
		setting.setSettingValue(value);
		return settingRepo.save(setting);
	}
}