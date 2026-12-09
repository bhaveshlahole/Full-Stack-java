package bhavesh.com.UsedCars.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import bhavesh.com.UsedCars.Entity.Setting;

@Repository
public interface SettingRepository extends JpaRepository<Setting, Integer> {

	Optional<Setting> findBySettingKey(String settingKey);
}