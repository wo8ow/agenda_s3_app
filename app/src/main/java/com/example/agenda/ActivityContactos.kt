package com.example.agenda
//1: Creo una nueva empty view activity
//2. Cuando se genera la vista xml, creo todos los elementos visuales
import android.app.DownloadManager
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONException
import org.json.JSONObject

class ActivityContactos : AppCompatActivity() {
    //3: instanciar, declaro todos los elementos en mi kt
    lateinit var txt_nombre: EditText
    lateinit var txt_apellido: EditText
    lateinit var txt_telefono: EditText
    lateinit var txt_correo: EditText
    lateinit var lbd_cod_persona: TextView
    lateinit var btn_nuevo: Button
    lateinit var btn_cancelar: Button
    lateinit var btn_guardar: Button
    lateinit var btn_actualizar: Button
    lateinit var btn_eliminar: Button

    //*para las listview es preciso agregar un adapter y un array
    lateinit var lista: ListView
    val codigos_contactos = ArrayList<String>()

    // 8:declaro como variable global en la clase para que se pueda utilizar en todos los metodos
    var url = "http://10.0.2.2/WS26AGENDA/Api/contacto.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_contactos)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        //5: llamar a la funcion
        mapeo()
        //6: Recojo el valor de la persona que inicia sesion y mostrar
        lbd_cod_persona.setText(intent.getStringExtra("cod_persona"))
        consultar()
        bbotones()
        lcajas()
        bcajas()
        btn_nuevo.isEnabled=true
        btn_nuevo.setOnClickListener {
            bbotones()
            lcajas()
            acajas()
            btn_guardar.isEnabled=true
            btn_cancelar.isEnabled=true
        }

        btn_cancelar.setOnClickListener {
            lcajas()
            bcajas()
            bbotones()
            btn_nuevo.isEnabled=true
        }

        btn_guardar.setOnClickListener {
            if(txt_nombre.text.toString().equals("")||
                txt_telefono.text.toString().equals("")||
                txt_correo.text.toString().equals("")||
                txt_apellido.text.toString().equals("")){
                Toast.makeText(this, "Faltas datos", Toast.LENGTH_LONG).show()
            }
        }
    }
    //4: genero mi funcion para encontrar mis variables
    fun mapeo(){
        txt_nombre = findViewById<EditText>(R.id.txt_nombre)
        txt_apellido = findViewById<EditText>(R.id.txt_apellido)
        txt_telefono = findViewById<EditText>(R.id.txt_telefono)
        txt_correo = findViewById<EditText>(R.id.txt_correo)
        lbd_cod_persona = findViewById<TextView>(R.id.lbl_cod_persona)
        btn_nuevo = findViewById<Button>(R.id.btn_nuevo)
        btn_cancelar = findViewById<Button>(R.id.btn_cancelar)
        btn_guardar = findViewById<Button>(R.id.btn_guardar)
        btn_actualizar = findViewById<Button>(R.id.btn_actualizar)
        btn_eliminar = findViewById<Button>(R.id.btn_eliminar)
        lista = findViewById<ListView>(R.id.lista)
    }

    fun bbotones(){
        btn_nuevo.isEnabled = false
        btn_cancelar.isEnabled = false
        btn_guardar.isEnabled = false
        btn_actualizar.isEnabled = false
        btn_eliminar.isEnabled = false
    }
    fun lcajas(){
        txt_nombre.setText("Nombres")
        txt_apellido.setText("Apellidos")
        txt_telefono.setText("Celular")
        txt_correo.setText("Correo")
    }

    fun bcajas(){
        txt_nombre.isEnabled=false
        txt_apellido.isEnabled=false
        txt_telefono.isEnabled=false
        txt_correo.isEnabled=false
    }

    fun acajas(){
        txt_nombre.isEnabled=true
        txt_apellido.isEnabled=true
        txt_telefono.isEnabled=true
        txt_correo.isEnabled=true
    }

    // 7: genero metodo para consultar datos del user que se loguea
    fun consultar(){
        val al = ArrayList<String>()
        val datos = JSONObject()
        datos.put("accion", "consultar")
        datos.put("cod_persona", lbd_cod_persona.text.toString())
        val rq = Volley.newRequestQueue(this)
        val jsor = JsonObjectRequest(Request.Method.POST, url, datos,
            { s->
                try{
                    val obj=(s)
                    if(obj.getBoolean("estado")){
                        val array = obj.getJSONArray("contactos")
                        for(i in 0 .. array.length()-1){
                            val fila = array.getJSONObject(i)
                            al.add(fila.getString("nombre")+" "+fila.getString("apellido"))
                            codigos_contactos.add(fila.getString("codigo"))
                        }
                        val ad = ArrayAdapter<String>(this, android.R.layout.simple_list_item_1,al)
                        lista.adapter=ad
                        ad.notifyDataSetChanged()
                    }
                    else{
                        Toast.makeText(this, obj.getString("mensaje"), Toast.LENGTH_LONG).show()
                    }
                }
                catch (e: JSONException){
                    Toast.makeText(this,e.toString(), Toast.LENGTH_LONG).show()
                }
            },
                {
                    volleyError -> Toast.makeText(this, volleyError.message, Toast.LENGTH_LONG).show()
                }
        )
        rq.add(jsor)
    }

    fun guardar() {
        val datos = JSONObject()
        try {
            datos.put("accion", "insertar")
            datos.put("nombre", txt_nombre.text.toString())
            datos.put("apellido", txt_apellido.text.toString())
            datos.put("telefono", txt_telefono.text.toString())
            datos.put("correo", txt_correo.text.toString())
            datos.put("cod_persona", lbd_cod_persona.text.toString())

            val rq = Volley.newRequestQueue(this)
            val jsor = JsonObjectRequest(Request.Method.POST, url, datos,
                { s ->
                    if (s.getBoolean("estado")) {
                        Toast.makeText(this, "Guardado correctamente", Toast.LENGTH_SHORT).show()
                        consultar()
                    } else {
                        Toast.makeText(this, s.getString("mensaje"), Toast.LENGTH_LONG).show()
                    }
                },
                { volleyError ->
                    Toast.makeText(this, volleyError.message, Toast.LENGTH_LONG).show()
                })
            rq.add(jsor)
        } catch (e: JSONException) {
            Toast.makeText(this, e.toString(), Toast.LENGTH_LONG).show()
        }
    }
}