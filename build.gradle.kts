plugins {
    kotlin("jvm") version "2.2.20" apply false
    id("com.gradleup.shadow") version "8.3.11" apply false
}

allprojects {
    group = "cn.huohuas001"
    // Keep the existing fork release version in one place for every module.
    version = providers.gradleProperty("version").get()

    repositories {
        // Resolve canonical artifacts from Maven Central first. Module-specific
        // repositories (for example Nukkit-MOT's Lanink repository) are added
        // by each module and must not be masked by a transient mirror failure.
        mavenCentral()
    }
}
