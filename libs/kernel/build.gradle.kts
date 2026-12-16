plugins {
    id("arqueo.java-conventions")
}

// The microkernel: loads, orders, connects and stops plugins. It knows nothing about statements, money, SQL or JavaFX;
// only the kernel API. Every feature of Arqueo is a plugin on top of it (ADR 0031).
dependencies {
    api(project(":libs:kernel-api"))
    testImplementation(libs.archunit)
}
