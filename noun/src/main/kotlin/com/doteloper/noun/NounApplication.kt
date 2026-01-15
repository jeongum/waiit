package com.doteloper.noun

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class NounApplication

fun main(args: Array<String>) {
	runApplication<NounApplication>(*args)
}
