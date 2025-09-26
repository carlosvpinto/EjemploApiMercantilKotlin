package com.carlosvpinto.pagomovilmercantil

import com.carlosvpinto.pagomovilmercantil.model.searchc2p.ClientIdentify
import com.carlosvpinto.pagomovilmercantil.model.searchc2p.MercantilSearchRequest
import com.carlosvpinto.pagomovilmercantil.model.searchc2p.MerchantIdentify
import com.carlosvpinto.pagomovilmercantil.model.searchc2p.MobileInfo
import com.carlosvpinto.pagomovilmercantil.model.searchc2p.SearchBy
import com.carlosvpinto.pagomovilmercantil.utils.RetrofitClient

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.carlosvpinto.pagomovilmercantil.Constants.integratorId
import com.carlosvpinto.pagomovilmercantil.Constants.merchantId
import com.carlosvpinto.pagomovilmercantil.Constants.secretKey
import com.carlosvpinto.pagomovilmercantil.Constants.terminalId
import com.carlosvpinto.pagomovilmercantil.databinding.FragmentMercantilSearchBinding

import com.carlosvpinto.pagomovilmercantil.utils.CryptoUtils
import com.google.gson.GsonBuilder
import kotlinx.coroutines.launch
import java.util.*

class MercantilSearchFragment : Fragment() {

    // Etiqueta para filtrar los logs en Logcat
    companion object {
        private const val TAG = "MercantilSearchFragment"
    }

    // Variable para ViewBinding
    private var _binding: FragmentMercantilSearchBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMercantilSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Configura el clic en el campo de fecha para mostrar el selector
        binding.editTextTransactionDate.setOnClickListener {
            showDatePickerDialog()
        }

        // Configura el clic en el botón de búsqueda
        binding.buttonSearch.setOnClickListener {
            // 1. Lee los datos en bruto y los limpia de espacios en blanco
            val customerPhoneRaw = binding.editTextPhoneNumber.text.toString().trim()
            val customerId = binding.editTextCustomerId.text.toString().trim()
            val reference = binding.editTextReference.text.toString().trim()
            val transactionDate = binding.editTextTransactionDate.text.toString().trim()
            val amount = binding.editTextAmount.text.toString().trim()

            // 2. Formatea el número de teléfono al formato internacional (58...)
            var formattedCustomerPhone = customerPhoneRaw
            if (formattedCustomerPhone.startsWith("0")) {
                formattedCustomerPhone = "58" + formattedCustomerPhone.substring(1)
            }

            // 3. Valida que todos los campos estén llenos
            if (formattedCustomerPhone.isNotEmpty() && customerId.isNotEmpty() && reference.isNotEmpty() && transactionDate.isNotEmpty() && amount.isNotEmpty()) {
                // Llama a la función de búsqueda con los datos limpios y formateados
                searchMercantilPayment(formattedCustomerPhone, customerId, reference, transactionDate, amount)
            } else {
                Toast.makeText(requireContext(), "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * Muestra un diálogo para que el usuario seleccione la fecha de la transacción.
     */
    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDayOfMonth ->
                // Formatea la fecha al formato YYYY-MM-DD requerido por la API
                val formattedDate = String.format("%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDayOfMonth)
                binding.editTextTransactionDate.setText(formattedDate)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        // Evita que el usuario seleccione fechas futuras
        datePickerDialog.datePicker.maxDate = System.currentTimeMillis()
        datePickerDialog.show()
    }

    /**
     * Construye la petición, la envía a la API del banco y procesa la respuesta.
     */

    private fun searchMercantilPayment(customerPhoneNumber: String, customerId: String, refNumber: String, transactionDate: String, amount: String) {
        // 1. Actualiza la UI para indicar que se está procesando la solicitud
        binding.textViewResult.isVisible = true
        binding.textViewResult.text = "Buscando transacción..."
        binding.buttonSearch.isEnabled = false

        // Prepara Gson para convertir objetos a JSON legible para los logs
        val gson = GsonBuilder().setPrettyPrinting().create()

        // 2. Inicia una corrutina para realizar la llamada de red fuera del hilo principal
        lifecycleScope.launch {
            try {
                // 3. Obtiene las credenciales seguras desde BuildConfig
                val merchantId = BuildConfig.MERCANTIL_MERCHANT_ID
                val integratorId = BuildConfig.MERCANTIL_INTEGRATOR_ID
                val terminalId = BuildConfig.MERCANTIL_TERMINAL_ID
                val clientId = BuildConfig.MERCANTIL_CLIENT_ID
                val secretKey = BuildConfig.MERCANTIL_SECRET_KEY
                val commercePhoneNumber = BuildConfig.MERCANTIL_PHONE_NUMBER

                // 4. Encripta los datos requeridos
                val encryptedCommercePhone = CryptoUtils.encrypt(commercePhoneNumber, secretKey)
                val encryptedCustomerPhone = CryptoUtils.encrypt(customerPhoneNumber, secretKey)

                // 5. Construye el objeto final 'requestBody' que se enviará a la API
                val requestBody = MercantilSearchRequest(
                    merchantIdentify = MerchantIdentify(integratorId, merchantId, terminalId),
                    clientIdentify = ClientIdentify("127.0.0.1", "Android App", MobileInfo("Android")),
                    searchBy = SearchBy(
                        amount = amount,
                        destinationMobileNumber = encryptedCommercePhone,
                        originMobileNumber = encryptedCustomerPhone,
                        paymentReference = refNumber,
                        transactionDate = transactionDate
                    )
                )

                // 6. Registra la petición que se va a enviar
                Log.d(TAG, "==================== PETICIÓN ENVIADA ====================")
                Log.d(TAG, gson.toJson(requestBody))
                Log.d(TAG, "==========================================================")

                // 7. Realiza la llamada a la API
                val response = RetrofitClient.instance.searchPayment(clientId, requestBody)

                // 8. Procesa la respuesta de la API
                if (response.isSuccessful && response.body() != null) {
                    // Leemos la respuesta como texto plano para evitar errores de conversión inmediatos
                    val jsonString = response.body()!!.string()

                    // Registra la respuesta cruda para depuración
                    Log.d(TAG, "==================== RESPUESTA CRUDA RECIBIDA (${response.code()}) ====================")
                    Log.d(TAG, jsonString)
                    Log.d(TAG, "==========================================================================")

                    try {
                        // Intenta convertir el texto a nuestro objeto de datos
                        val searchResult = gson.fromJson(jsonString, com.carlosvpinto.pagomovilmercantil.model.searchc2p.MercantilSearchResponse::class.java)

                        // Accede al primer elemento de la lista
                        if (!searchResult.transactionList.isNullOrEmpty()) {
                            val firstTransaction = searchResult.transactionList.first()
                            val resultText = """
                                ¡Transacción Encontrada!
                                Referencia: ${firstTransaction.paymentReference}
                                Código Autorización: ${firstTransaction.authorizationCode}
                                Monto: ${firstTransaction.amount} Bs.
                            """.trimIndent()
                            binding.textViewResult.text = resultText
                        } else {
                            binding.textViewResult.text = "Transacción no encontrada."
                        }
                    } catch (e: Exception) {
                        // Si la conversión falla, registra el error exacto
                        Log.e(TAG, "¡ERROR DE PARSEO! La conversión de JSON a objeto falló.", e)
                        binding.textViewResult.text = "Error al interpretar la respuesta del banco."
                    }

                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e(TAG, "==================== RESPUESTA DE ERROR (${response.code()}) ====================")
                    Log.e(TAG, "Cuerpo del error: $errorBody")
                    Log.e(TAG, "========================================================================")
                    binding.textViewResult.text = "Error al consultar: ${response.code()}"
                }

            } catch (e: Exception) {
                // Captura cualquier otro error, como problemas de red
                Log.e(TAG, "==================== EXCEPCIÓN EN LA LLAMADA ====================")
                Log.e(TAG, "Ocurrió una excepción", e)
                Log.e(TAG, "=================================================================")
                binding.textViewResult.text = "Error de conexión: ${e.message}"
            } finally {
                // 9. Restaura el estado de la UI al finalizar
                binding.buttonSearch.isEnabled = true
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Limpia la referencia a la vista para evitar memory leaks
        _binding = null
    }
}