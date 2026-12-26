"""Use only on an isolated test server. Leaves its test data in place."""
from concurrent.futures import ThreadPoolExecutor
from urllib.request import Request,urlopen
from urllib.error import HTTPError
from threading import Barrier
import os,json,secrets
base="http://localhost:8080/api/v1/"
def call(path,body=None,token=None,expect=None):
 headers={'Content-Type':'application/json'}
 if token:headers['Authorization']='Bearer '+token
 req=Request(base+path,None if body is None else json.dumps(body).encode(),headers)
 try:
  res=urlopen(req,timeout=12)
 except HTTPError as e:res=e
 if expect is not None:
  assert res.status==expect,(path,res.status)
  return json.load(res).get('data')
 return res.status
run=secrets.token_hex(7)
a=call('auth/login',dict(email=os.environ['APP_BOOTSTRAP_ADMIN_EMAIL'],password=os.environ['APP_BOOTSTRAP_ADMIN_PASSWORD']),expect=200)['accessToken']
c=call('auth/register',dict(fullName='QA',email=run+'@example.test',password=secrets.token_hex(14)),expect=201)['accessToken']
cat=call('categories',dict(name=run),a,200)['id']
pid=call('products',dict(categoryId=cat,name='Last unit',sku=run,unitPrice=20),a,201)['id']
call('inventory/adjustments',dict(productId=pid,quantityDelta=1,reason='Race fixture'),a,200)
def race(path,body,expected):
 gate=Barrier(6)
 def send(_):
  gate.wait()
  return call(path,body,c)
 with ThreadPoolExecutor(6) as pool:
  results=sorted(pool.map(send,range(6)))
 assert results==[expected]+[409]*5,results
 print(path,results)
race('orders',dict(items=[dict(productId=pid,quantity=1)]),201)
stock='inventory/'+str(pid)
assert call(stock,None,a,200)['availableQuantity']==0
orders=call('orders',None,c,200)
assert orders['totalElements']==1
race('orders/'+str(orders['content'][0]['id'])+'/cancellation',{},200)
assert call(stock,None,a,200)['availableQuantity']==1
assert len(call(stock+'/movements',None,a,200))==3
print('PASS final stock 1 and 3 ledger entries')
