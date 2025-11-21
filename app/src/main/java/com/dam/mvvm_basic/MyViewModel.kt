package com.dam.mvvm_basic

import android.util.Log
import androidx.compose.material3.ElevatedSuggestionChip
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class MyViewModel(): ViewModel() {

    // etiqueta para logcat
    private val TAG_LOG = "miDebug"

    // estados del juego
    // usamos LiveData para que la IU se actualice
    // patron de diseño observer
    val estadoActual = MutableStateFlow(Estados.INICIO)

    // este va a ser nuestra lista para la secuencia random
    // usamos mutable, ya que la queremos modificar
    var _numbers = MutableStateFlow(0)

    // inicializamos variables cuando instanciamos
    init {
        // estado inicial
        Log.d(TAG_LOG, "Inicializamos ViewModel - Estado: ${estadoActual.value}")
    }

    /**
     * crear entero random
     */
    fun crearRandom() {
        // cambiamos estado, por lo tanto la IU se actualiza
        estadoActual.value = Estados.GENERANDO
        _numbers.value = (0..3).random()
        Log.d(TAG_LOG, "creamos random ${_numbers.value} - Estado: ${estadoActual.value}")
        actualizarNumero(_numbers.value)
    }

    fun actualizarNumero(numero: Int) {
        Log.d(TAG_LOG, "actualizamos numero en Datos - Estado: ${estadoActual.value}")
        Datos.numero = numero
        // cambiamos estado, por lo tanto la IU se actualiza
        estadoActual.value = Estados.ADIVINANDO
    }

    /**
     * comprobar si el boton pulsado es el correcto
     * @param ordinal: Int numero de boton pulsado
     * @return Boolean si coincide TRUE, si no FALSE
     */
    fun comprobar(ordinal: Int): Boolean {
        Log.d(TAG_LOG, "comprobamos - Estado: ${estadoActual.value}")
        return if (ordinal == Datos.numero) {
            Log.d(TAG_LOG, "es correcto")
            estadoActual.value = Estados.INICIO
            Log.d(TAG_LOG, "GANAMOS - Estado: ${estadoActual.value}")
            //lanzamos estados auxiliares en paralelo
            estadosAuxiliares("Ganador")
            true
        } else {
            Log.d(TAG_LOG, "no es correcto")
            estadoActual.value = Estados.ADIVINANDO
            Log.d(TAG_LOG, "otro intento - Estado: ${estadoActual.value}")
            //lanzamos estados auxiliares en paralelo
            estadosAuxiliares("Fallo")
            false
        }
    }

    /**
     * Corutina que lanza estados auxiliares
     */
    fun estadosAuxiliares(msg: String = "") {
        viewModelScope.launch {
            // inicializamos estado auxiliar
            // los recorremos
            var estadoAux = EstadosAuxiliares.AUX1
            Log.d(TAG_LOG, "estado (corutina): ${estadoAux}")
            Log.d(TAG_LOG, "mensaje (corutina): ${msg}")
            delay(1500)
            estadoAux = EstadosAuxiliares.AUX2
            Log.d(TAG_LOG, "estado (corutina): ${estadoAux}")
            Log.d(TAG_LOG, "mensaje (corutina): ${msg}")
            delay(1500)
            estadoAux = EstadosAuxiliares.AUX3
            Log.d(TAG_LOG, "estado (corutina): ${estadoAux}")
            Log.d(TAG_LOG, "mensaje (corutina): ${msg}")
            delay(1500)
        }
    }
    var estadoAux = MutableStateFlow(EstadosAuxiliares.AUX1)
    val numerocuentaAtras = MutableStateFlow<Int>(5)
    fun cuentaAtras(numero: Int){
        estadoActual.value = Estados.ADIVINANDO
        Log.d("Cuenta atras","$numero")
        viewModelScope.launch {
            while(numerocuentaAtras.value > 0){
                numerocuentaAtras.value -= 1
                delay(200*numero.toLong())
                cambiarEstadoAUX()
                Log.d("EstadosAUX cuenta atras","$estadoAux")
                if(numerocuentaAtras.value == 1 && comprobar(_numbers.value) == false){
                    estadoActual.value = Estados.INICIO
                }
            }
            regresarCuentaAtras()
        }
    }

    fun regresarCuentaAtras(){
        if(numerocuentaAtras.value == 0){
            numerocuentaAtras.value = 5
        }
    }

    fun cambiarEstadoAUX(){
        if(numerocuentaAtras.value == 5){
            estadoAux.value = EstadosAuxiliares.AUX1
        }else if(numerocuentaAtras.value == 4){
            estadoAux.value = EstadosAuxiliares.AUX2
        }else if(numerocuentaAtras.value == 3){
            estadoAux.value = EstadosAuxiliares.AUX3
        }else if(numerocuentaAtras.value == 2){
            estadoAux.value = EstadosAuxiliares.AUX4
        }else if(numerocuentaAtras.value == 2){
            estadoAux.value = EstadosAuxiliares.AUX5
        }
    }
}