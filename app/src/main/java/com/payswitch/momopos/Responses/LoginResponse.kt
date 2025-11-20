package com.payswitch.momopos.Responses


class LoginResponse (
   val status :String? = null,
   val message :String? = null,
   val data: Data
)

class Data(

   val key : String? =null
)

