"""Run on a disposable database with the Vite and Spring servers running."""
import os, time, secrets
from playwright.sync_api import sync_playwright,expect
from pathlib import Path
run=str(time.time_ns())[-10:]
password=secrets.token_hex(12)
with sync_playwright() as browser:
 b=browser.chromium.launch(executable_path=os.environ.get("CHROMIUM","/usr/bin/chromium"),args=['--no-sandbox'])
 p=b.new_page(viewport={'width':1440,'height':980})
 p.set_default_timeout(6000)
 errors=[]
 p.on("pageerror",lambda e:errors.append(type(e).__name__))
 p.on("console",lambda m:errors.append(m.type) if m.type=='error' else None)
 p.on("dialog",lambda d:d.accept())
 base='http://localhost:5173'
 def click(t):p.get_by_text(t,exact=True).first.click()
 def fill(k,v):p.locator('[name="'+k+'"]').first.fill(v)
 def show(t):p.get_by_text(t,exact=True).first.wait_for()
 def login(email,pw):
  fill('email',email);fill('password',pw);click('Sign in');show('Overview')
 def shot(name):
  p.wait_for_timeout(500)
  p.screenshot(path='/tmp/'+name+'.png')
  assert p.evaluate('document.documentElement.scrollWidth<=innerWidth'),name
 try:
  p.goto(base+'/orders');show('Welcome back');shot('login')
  login(os.environ['APP_BOOTSTRAP_ADMIN_EMAIL'],os.environ['APP_BOOTSTRAP_ADMIN_PASSWORD'])
  click('Categories');click('+ Add category');p.get_by_label('Name',exact=True).fill('Accessories '+run);click('Save category');show('Accessories '+run)
  click('Products');click('+ Add product');click('Save product');p.get_by_role("alert").first.wait_for()
  fill('name','Travel dock '+run);fill('sku','NX'+run);p.locator('select[name=categoryId]').select_option(label='Accessories '+run);fill('unitPrice','120');click('Save product')
  p.get_by_placeholder('Search products').fill('NX'+run);show('Travel dock '+run);shot('products')
  click('Inventory');p.get_by_placeholder('Name or SKU').fill('NX'+run);show('Travel dock '+run);click('Adjust / history');fill('quantityDelta','20');fill('reason','Opening balance');click('Apply adjustment');show('Opening balance')
  click('Customers');show('Directory');click('Reports');show('Orders by placement date · UTC')
  click('Staff access');fill('fullName','Operations');fill('email','staff'+run+'@example.test');fill('password',password);click('Create staff user');show('Staff account created.')
  click('Overview');show('Order status');shot('admin')
  p.get_by_title('Sign out').click();login('staff'+run+'@example.test',password);show('Stock overview');assert not p.get_by_text('Staff access').count()
  p.get_by_title('Sign out').click();click('Create customer account');fill('fullName','QA customer');fill('email','customer'+run+'@example.test');fill('password',password);click('Create account');show('My overview')
  p.goto(base+'/staff');show('My overview');click('Products');p.get_by_placeholder('Search products').fill('NX'+run);show('Travel dock '+run);click('Order');click('Place order');show('Order total');click('Cancel order');show('Order cancelled and stock released')
  p.get_by_label('Close',exact=True).click();p.set_viewport_size({'width':390,'height':844});shot('mobile');click('Overview');show('Order status');shot('phone')
  assert not errors,errors
  print('PASS admin / manager / customer / responsive / console')
 except:
  p.screenshot(path='/tmp/fail.png')
  raise
 finally:b.close()
