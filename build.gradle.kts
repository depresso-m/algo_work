plugins {
    id("java")
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation(files("heroes_student_task/libs/heroes_task_lib-1.0-SNAPSHOT.jar"))
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

sourceSets {
    main {
        java.srcDir("heroes_student_task/src")
    }
    test {
        java.srcDir("heroes_student_task/test")
    }
}

tasks.test {
    useJUnitPlatform()
}