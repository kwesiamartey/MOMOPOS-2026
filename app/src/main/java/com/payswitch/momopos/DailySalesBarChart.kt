package com.payswitch.momopos

import android.R
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.payswitch.momopos.ViewModel.ViewModelClass
import com.payswitch.momopos.databinding.ActivityDailySalesBarChartBinding
import com.payswitch.momopos.databinding.ActivityTadaysSalesBinding
import java.text.SimpleDateFormat
import java.util.Date


class DailySalesBarChart : AppCompatActivity() {

    lateinit var _bind: ActivityDailySalesBarChartBinding
    val bind get() = _bind
    // on below line we are creating
    // variables for our bar chart


    val viewModelClass by lazy {
        ViewModelProvider(this).get(ViewModelClass::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _bind = ActivityDailySalesBarChartBinding.inflate(layoutInflater)
        setContentView(bind.root)

        //bind.bottom_app_bar.setBackgroundColor(resources.getColor(R.color.white));
        /*supportActionBar!!.show()
        supportActionBar!!.title = "Weekly Sales"
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)*/

        val s = SimpleDateFormat("dd/MM/yyyy")
        val format: String = s.format(Date())
        val timeStamp = format

        viewModelClass.getTransactionsData.observe(this, androidx.lifecycle.Observer { me ->

            val status = me.filter {
                it.status!! != "Approved"// && it.date == timeStamp
            }

            runOnUiThread {
                bind.overviewTransaction.txtFailed.text = status.size.toString()
            }

            val stat = me.filter {
                it.status!! == "Approved" // && it.date == timeStamp
            }

            runOnUiThread {
                bind.overviewTransaction.txtSuccess.text = stat.size.toString()
            }

        })

        bind.wrapper.today.setOnClickListener {
            val intent = Intent(this@DailySalesBarChart, ActivityHistory::class.java)
            startActivity(intent)
        }
        bind.wrapper.yesterday.setOnClickListener {
            val intent = Intent(this@DailySalesBarChart, ActivityYesterdayHistory::class.java)
            startActivity(intent)
        }
        bind.wrapper.thisweek.setOnClickListener {
            val intent = Intent(this@DailySalesBarChart, ActivitythisweekHistory::class.java)
            startActivity(intent)
        }
        bind.wrapper.lastweek.setOnClickListener {
            val intent = Intent(this@DailySalesBarChart, ActivityLastWeek::class.java)
            startActivity(intent)
        }
        bind.wrapper.thismonth.setOnClickListener {
            val intent = Intent(this@DailySalesBarChart, ActivityThisMonth::class.java)
            startActivity(intent)
        }

        bind.btnArrowBack.setOnClickListener {
            val intent = Intent(this@DailySalesBarChart, ActivityHomePage::class.java)
            startActivity(intent)

        }

        bind.bottomIcons.navHome.setOnClickListener {
            val update_pin_intent = Intent(this@DailySalesBarChart, ActivityHomePage::class.java)
            startActivity(update_pin_intent)
        }

        bind.bottomIcons.navTransaction.setOnClickListener {
            val update_pin_intent = Intent(this@DailySalesBarChart, ActivityHistory::class.java)
            startActivity(update_pin_intent)
        }

        bind.bottomIcons.navAnalytics.setOnClickListener {
            //this.supportFragmentManager.beginTransaction().replace(android.R.id.content, DailySalesBarChart()).commit()

            val intent = Intent(this@DailySalesBarChart, DailySalesBarChart::class.java)
            startActivity(intent)

            /*val alertDialog = AlertDialog.Builder(this)
            alertDialog.setMessage("Are you sure you want to logout")
            alertDialog.setNegativeButton("Cancel"){_,_->

            }
            alertDialog.setPositiveButton("Continue"){_,_->
                DB(this).updateDelete()
                    .apply {
                        Toast.makeText(this@ActivityHomePage, "Logged out", Toast.LENGTH_LONG).show()
                        finishAffinity()
                    }

            }.show()*/
        }


        val content = ("\n" +
                "<html>\n" +
                "  <head>\n" +
                "    <script type=\"text/javascript\" src=\"https://www.gstatic.com/charts/loader.js\"></script>\n" +
                "    <script type=\"text/javascript\">\n" +
                "      google.charts.load('current', {'packages':['corechart']});\n" +
                "      google.charts.setOnLoadCallback(drawVisualization);\n" +
                "\n" +
                "      function drawVisualization() {\n" +
                "        // Some raw data (not necessarily accurate)\n" +
                "        var data = google.visualization.arrayToDataTable([\n" +
                "          ['Month', 'Approved', 'Failed'],\n" +
                "          ['Jan',  665,       224.6],\n" +
                "          ['Feb',  835,       382],\n" +
                "          ['Mar',  157,       163],\n" +
                "          ['Apr',  139,       179.4],\n" +
                "          ['May',  236,      100.6],\n" +
                "          ['Jun',  336,      149.6],\n" +
                "          ['July',  436,     139.6],\n" +
                "          ['Aug',  536,      169.6],\n" +
                "          ['Sep',  636,      219.6],\n" +
                "          ['Oct',  736,      169.6],\n" +
                "          ['Nov',  236,      159.6],\n" +
                "          ['Dec',  186,      269.6],\n" +
                "        ]);\n" +
                "\n" +
                "        var options = {\n" +
                "    \n" +
                "          hAxis: {title: 'Month'},\n" +
                "          seriesType: 'bars',\n" +
                "          colors:['#32cd32','#f08080'],\n" +
                "          chartArea:{left:50,top:30,width:'80%',height:'75%'},\n" +
                "          series: {5: {type: 'line'}}\n" +
                "        };\n" +
                "\n" +
                "        var chart = new google.visualization.ComboChart(document.getElementById('chart_div'));\n" +
                "        chart.draw(data, options);\n" +
                "      }\n" +
                "    </script>\n" +
                "  </head>\n" +
                "  <body>\n" +
                "    <div id=\"chart_div\" style=\"width:600px; height: 100%; text-align:center; \"></div>\n" +
                "  </body>\n" +
                "</html>\n")

        val webSettings = bind.idBarChart.settings
        webSettings.javaScriptEnabled = true
        bind.idBarChart.requestFocusFromTouch()
        bind.idBarChart.loadDataWithBaseURL(
            "file:///android_asset/",
             content,
            "text/html",
            "utf-8",
            null
        )
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> {
                val i = Intent(this, ActivityHomePage::class.java)
                startActivity(i)
            }
        }
        return super.onOptionsItemSelected(item)
    }
}